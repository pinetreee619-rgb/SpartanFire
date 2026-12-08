#!/usr/bin/env python3
"""Check the production JAR against the SpartanFire 1.20.1 item and resource inventory."""

import argparse
from contextlib import ExitStack
import json
import re
import sys
from zipfile import BadZipFile, ZipFile


ASSETS = "assets/spartanfire"
DATA = "data/spartanfire"
WEAPON_TYPES = {
    "battle_hammer": "battle_hammers", "battleaxe": "battleaxes",
    "boomerang": "boomerangs", "dagger": "daggers", "flanged_mace": "flanged_maces",
    "glaive": "glaives", "greatsword": "greatswords", "halberd": "halberds",
    "heavy_crossbow": "heavy_crossbows", "javelin": "javelins", "katana": "katanas",
    "lance": "lances", "longbow": "longbows", "longsword": "longswords",
    "parrying_dagger": "parrying_daggers", "pike": "pikes", "quarterstaff": "quarterstaves",
    "rapier": "rapiers", "saber": "sabers", "scythe": "scythes", "spear": "spears",
    "throwing_knife": "throwing_knives", "tomahawk": "tomahawks", "warhammer": "warhammers",
}
BASE_MATERIALS = {
    "dragon_bone": "dragonbone",
    "desert_myrmex_chitin": "myrmexdesert",
    "jungle_myrmex_chitin": "myrmexjungle",
    "fire_dragonsteel": "dragonsteel_fire",
    "ice_dragonsteel": "dragonsteel_ice",
    "lightning_dragonsteel": "dragonsteel_lightning",
}
UPGRADES = {
    "flamed_dragon_bone": ("dragon_bone", "fire_dragon_blood"),
    "iced_dragon_bone": ("dragon_bone", "ice_dragon_blood"),
    "lightning_dragon_bone": ("dragon_bone", "lightning_dragon_blood"),
    "desert_myrmex_stinger": ("desert_myrmex_chitin", "myrmex_stinger"),
    "jungle_myrmex_stinger": ("jungle_myrmex_chitin", "myrmex_stinger"),
}
MATERIALS = BASE_MATERIALS.keys() | UPGRADES.keys()
THROWABLES = {"boomerang", "javelin", "throwing_knife", "tomahawk"}
MELEE = WEAPON_TYPES.keys() - THROWABLES - {"longbow", "heavy_crossbow"}
WEAPONS = {
    f"{material}_{weapon_type}": (material, weapon_type)
    for material in MATERIALS for weapon_type in WEAPON_TYPES
}
COMPONENTS = {"witherbone_handle", "witherbone_pole"}
COMPONENT_RECIPES = {
    f"{component}_from_{ingredient}": component
    for component in COMPONENTS for ingredient in ("leather", "string", "wool")
}
ITEMS = WEAPONS.keys() | COMPONENTS
RECIPE_RESULTS = {**{name: name for name in WEAPONS}, **COMPONENT_RECIPES}
IDENTIFIER = re.compile(r"[a-z0-9_.-]+:[a-z0-9_./-]+\Z")


def unique_object(pairs):
    result = {}
    for name, value in pairs:
        if name in result:
            raise ValueError(f"duplicate JSON key {name!r}")
        result[name] = value
    return result


class Archive:
    def __init__(self, archive):
        self.archive = archive
        self.paths = set(archive.namelist())

    def read_json(self, path):
        try:
            return json.loads(self.archive.read(path), object_pairs_hook=unique_object)
        except (KeyError, ValueError) as exc:
            raise ValueError(f"{self.archive.filename}: {path}: {exc}") from exc

    def names(self, prefix, extension=".json"):
        return {
            path.removeprefix(prefix).removesuffix(extension)
            for path in self.paths if path.startswith(prefix) and path.endswith(extension)
        }


def require(condition, message):
    if not condition:
        raise ValueError(message)


def same_items(actual, expected, description):
    missing = sorted(expected - actual)
    extra = sorted(actual - expected)
    require(not missing and not extra, f"{description}: missing {missing}; unexpected {extra}")


def asset_path(identifier, directory, extension=".json"):
    require(bool(IDENTIFIER.fullmatch(identifier)), f"Invalid resource identifier {identifier!r}")
    namespace, name = identifier.split(":")
    return f"assets/{namespace}/{directory}/{name}{extension}"


def assert_reference(identifier, path, archives):
    namespace = identifier.lstrip("#").split(":")[0]
    if namespace in archives:
        require(path in archives[namespace].paths, f"Unresolved {identifier} ({path})")


def validate_metadata(mod):
    metadata = mod.read_json("fabric.mod.json")
    require(metadata["id"] == "spartanfire", "Incorrect mod ID")
    dependencies = metadata["depends"]
    require(dependencies["minecraft"] == "26.3", "Unexpected Minecraft target")
    require({"fabricloader", "fabric-api", "java", "iceandfire", "spartanweaponry"} <= dependencies.keys(),
            "Missing a mandatory Fabric or parent mod dependency")
    for stage in ("spartanweaponry", "client"):
        entrypoints = metadata["entrypoints"][stage]
        require(bool(entrypoints), f"Missing {stage} entrypoint")
        for entrypoint in entrypoints:
            class_name = entrypoint.replace(".", "/") + ".class"
            require(class_name in mod.paths, f"Missing {stage} entrypoint class {entrypoint}")
    require(any(path.startswith("LICENSE") for path in mod.paths), "Missing distribution license")
    if icon := metadata.get("icon"):
        require(icon in mod.paths, f"Missing mod icon {icon}")
    require("META-INF/mods.toml" not in mod.paths, "Legacy Forge metadata is present")


def model_references(node, archives):
    node_type = node["type"]
    if node_type == "minecraft:model":
        model = node["model"]
        assert_reference(model, asset_path(model, "models"), archives)
        return {model}
    if node_type == "minecraft:condition":
        return model_references(node["on_true"], archives) | model_references(node["on_false"], archives)
    if node_type == "minecraft:range_dispatch":
        references = model_references(node["fallback"], archives)
        for entry in node["entries"]:
            references.update(model_references(entry["model"], archives))
        return references
    require(node_type == "minecraft:composite", f"Unexpected item-model type {node_type}")
    return set.union(*(model_references(child, archives) for child in node["models"]))


def item_model_names(name):
    if name in COMPONENTS:
        return {name}
    _, weapon_type = WEAPONS[name]
    if weapon_type in MELEE:
        states = {"_throwing", "_blocking"}
    elif weapon_type in THROWABLES:
        states = {"_throwing"}
    else:
        states = {"_pulling_0", "_pulling_1", "_pulling_2"}
        if weapon_type == "heavy_crossbow":
            states.update(("_loaded", "_firing"))
    return {name} | {name + state for state in states}


def validate_assets(mod, archives):
    same_items(mod.names(f"{ASSETS}/items/"), ITEMS, "Item definitions")
    expected_models = set.union(*(item_model_names(name) for name in ITEMS))
    same_items(mod.names(f"{ASSETS}/models/item/"), expected_models, "Item geometry")
    for name in sorted(ITEMS):
        item = mod.read_json(f"{ASSETS}/items/{name}.json")
        model_ids = model_references(item["model"], archives)
        actual = {identifier.removeprefix("spartanfire:item/")
                  for identifier in model_ids if identifier.startswith("spartanfire:item/")}
        same_items(actual, item_model_names(name), f"{name} item-model states")
    textures = set()
    for name in sorted(expected_models):
        model = mod.read_json(f"{ASSETS}/models/item/{name}.json")
        require("loader" not in model and "overrides" not in model, f"Obsolete Forge model {name}")
        if parent := model.get("parent"):
            assert_reference(parent, asset_path(parent, "models"), archives)
        for texture in model["textures"].values():
            if texture.startswith("#"):
                continue
            texture_path = asset_path(texture, "textures", ".png")
            assert_reference(texture, texture_path, archives)
            if texture.startswith("spartanfire:"):
                require(mod.archive.read(texture_path).startswith(b"\x89PNG\r\n\x1a\n"),
                        f"Invalid PNG {texture_path}")
                textures.add(texture)
    same_items(mod.names(f"{ASSETS}/textures/item/", ".png"),
               {name.removeprefix("spartanfire:item/") for name in textures}, "Used weapon textures")
    for locale in ("en_us", "ru_ru", "zh_cn"):
        lang = mod.read_json(f"{ASSETS}/lang/{locale}.json")
        names = {name.removeprefix("item.spartanfire.") for name in lang if name.startswith("item.spartanfire.")}
        same_items(names, ITEMS, f"{locale} item translations")
        require(bool(lang.get("itemGroup.spartanfire")), f"Missing {locale} creative tab title")
    return len(expected_models), len(textures)


def validate_ingredient(identifier, archives):
    require(isinstance(identifier, str) and bool(IDENTIFIER.fullmatch(identifier.lstrip("#"))),
            f"Invalid recipe ingredient {identifier!r}")
    namespace, path = identifier.lstrip("#").split(":")
    if identifier.startswith("#"):
        assert_reference(identifier, f"data/{namespace}/tags/item/{path}.json", archives)
    else:
        assert_reference(identifier, f"assets/{namespace}/items/{path}.json", archives)


def validate_recipes(mod, archives):
    same_items(mod.names(f"{DATA}/recipe/"), RECIPE_RESULTS.keys(), "Recipe IDs")
    advancement_paths = {
        path.rsplit("/", 1)[-1].removesuffix(".json"): path for path in mod.paths
        if path.startswith(f"{DATA}/advancement/recipes/") and path.endswith(".json")
    }
    same_items(advancement_paths.keys(), RECIPE_RESULTS.keys(), "Recipe unlock advancement IDs")
    for name, output in sorted(RECIPE_RESULTS.items()):
        recipe = mod.read_json(f"{DATA}/recipe/{name}.json")
        result = recipe["result"]
        require(result["id"] == f"spartanfire:{output}", f"Wrong output for {name}")
        conditions = []
        if name in WEAPONS:
            material, weapon_type = WEAPONS[name]
            conditions = [{"condition": "spartanweaponry:type_disabled", "disabled": [weapon_type]}]
            require(recipe["group"] == f"spartanweaponry:{weapon_type}", f"Wrong recipe group for {name}")
        require(recipe.get("fabric:load_conditions", []) == conditions, f"Wrong Fabric load condition for {name}")
        if recipe["type"] == "minecraft:crafting_shaped":
            pattern, key = recipe["pattern"], recipe["key"]
            require(1 <= len(pattern) <= 3 and 1 <= len(pattern[0]) <= 3
                    and all(len(row) == len(pattern[0]) for row in pattern), f"Invalid recipe grid for {name}")
            same_items(set("".join(pattern)) - {" "}, key.keys(), f"{name} recipe symbols")
            ingredients = list(key.values())
        else:
            require(recipe["type"] == "minecraft:crafting_shapeless", f"Wrong recipe type for {name}")
            ingredients = recipe["ingredients"]
            require(1 <= len(ingredients) <= 9, f"Too many shapeless ingredients for {name}")
        for ingredient_id in ingredients:
            validate_ingredient(ingredient_id, archives)
        if name in WEAPONS:
            require(result.get("count", 1) == 1, f"Wrong output count for {name}")
            if material in UPGRADES:
                previous, additive = UPGRADES[material]
                require(sorted(ingredients) == sorted((f"spartanfire:{previous}_{weapon_type}", f"iceandfire:{additive}")),
                        f"Wrong upgrade ingredients for {name}")
            else:
                material_tag = f"#iceandfire:repairs/{BASE_MATERIALS[material]}"
                require(material_tag in ingredients and recipe["type"] == "minecraft:crafting_shaped",
                        f"Wrong base material for {name}")
        elif name.endswith("_from_string"):
            require(result.get("count", 1) == 1 and "#c:strings" in ingredients and "#c:bones/wither" in ingredients,
                    f"Wrong string recipe for {name}")
        else:
            wrap = "#c:leathers" if name.endswith("_from_leather") else "#minecraft:wool"
            bones = 8 if output == "witherbone_pole" else 4
            require(result.get("count") == 4 and ingredients.count("#c:bones/wither") == bones and wrap in ingredients,
                    f"Wrong bulk recipe for {name}")
        advancement = mod.read_json(advancement_paths[name])
        recipe_id = f"spartanfire:{name}"
        require(advancement["rewards"]["recipes"] == [recipe_id], f"Wrong unlock for {name}")
        require(advancement["criteria"]["has_the_recipe"] == {
            "trigger": "minecraft:recipe_unlocked",
            "conditions": {"recipes": recipe_id},
        }, f"Invalid recipe-unlocked criterion for {name}")
        require(advancement.get("fabric:load_conditions", []) == conditions, f"Wrong unlock load condition for {name}")


def tagged_weapons(mod, namespace, tag):
    return set(mod.read_json(f"data/{namespace}/tags/item/{tag}.json")["values"])


def validate_tags_and_profiles(mod, archives):
    grouped = {
        weapon_type: {f"spartanfire:{material}_{weapon_type}" for material in MATERIALS}
        for weapon_type in WEAPON_TYPES
    }
    for weapon_type, tag in WEAPON_TYPES.items():
        same_items(tagged_weapons(mod, "spartanweaponry", tag), grouped[weapon_type], tag)
    enchantable = {
        "minecraft": {
            "bow": {"longbow"}, "crossbow": {"heavy_crossbow"}, "durability": WEAPON_TYPES.keys(),
            "melee_weapon": MELEE, "sharp_weapon": MELEE, "sweeping": MELEE,
        },
        "spartanweaponry": {
            "boomerang": {"boomerang"}, "heavy_crossbow": {"heavy_crossbow"}, "throwing_weapon": THROWABLES,
        },
    }
    for namespace, tags in enchantable.items():
        for tag, weapon_types in tags.items():
            path = f"enchantable/{tag}"
            expected = set.union(*(grouped[weapon_type] for weapon_type in weapon_types))
            same_items(tagged_weapons(mod, namespace, path), expected, f"{namespace}:{path}")
    same_items(mod.names(f"{DATA}/tags/spartanweaponry/weapon_traits/"), MATERIALS, "Material trait tags")
    enabled_profiles = WEAPON_TYPES.keys() - {"boomerang", "longbow", "heavy_crossbow"}
    profiles = {name for name, (_, weapon_type) in WEAPONS.items() if weapon_type in enabled_profiles}
    same_items(mod.names(f"{DATA}/weapon_attributes/"), profiles, "Better Combat profiles")
    for name in sorted(profiles):
        _, weapon_type = WEAPONS[name]
        parent_type = "dagger" if weapon_type == "parrying_dagger" else weapon_type
        profile = mod.read_json(f"{DATA}/weapon_attributes/{name}.json")
        require(profile == {"parent": f"spartanweaponry:base/{parent_type}"}, f"Incorrect Better Combat parent for {name}")
        assert_reference(profile["parent"], f"data/spartanweaponry/weapon_attributes/base/{parent_type}.json", archives)
    return len(profiles)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("jar", help="SpartanFire production Fabric JAR")
    parser.add_argument("--ice-and-fire", help="Optional Ice and Fire JAR to validate ingredient references")
    parser.add_argument("--spartan-weaponry", help="Optional Spartan Weaponry JAR to validate models and profiles")
    args = parser.parse_args()
    try:
        with ExitStack() as stack:
            mod = Archive(stack.enter_context(ZipFile(args.jar)))
            archives = {"spartanfire": mod}
            for namespace, path in (("iceandfire", args.ice_and_fire), ("spartanweaponry", args.spartan_weaponry)):
                if path:
                    archives[namespace] = Archive(stack.enter_context(ZipFile(path)))
            require(len(mod.paths) == len(mod.archive.namelist()), "Duplicate JAR entries")
            validate_metadata(mod)
            models, textures = validate_assets(mod, archives)
            validate_recipes(mod, archives)
            profiles = validate_tags_and_profiles(mod, archives)
    except (OSError, BadZipFile, ValueError, KeyError, TypeError) as exc:
        print(f"SpartanFire JAR validation failed: {exc}", file=sys.stderr)
        return 1

    print(f"Verified {len(ITEMS)} items, {len(RECIPE_RESULTS)} recipes and unlocks, "
          f"{models} geometry models, {textures} item textures, and {profiles} Better Combat profiles.")
    checked = sorted(archives.keys() - {"spartanfire"})
    print(f"Dependency JAR references checked: {', '.join(checked) or 'none (optional inputs)'}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
