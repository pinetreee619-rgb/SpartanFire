package krelox.spartanfire;

import com.oblivioussp.spartanweaponry.api.SpartanWeaponryAPI;
import com.oblivioussp.spartanweaponry.api.WeaponMaterial;
import com.oblivioussp.spartanweaponry.item.ThrowingWeaponItem;
import com.oblivioussp.spartanweaponry.util.WeaponFactory;
import com.oblivioussp.spartanweaponry.util.WeaponFactory.WeaponFunction;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SpartanFire implements ModInitializer {
    public static final String MODID = "spartanfire";

    private static final Set<Item> LEGENDARY_WEAPONS = new HashSet<>();

    @Override
    public void onInitialize() {
        SpartanWeaponryAPI.assertAPIVersion(MODID, 12);
        List<WeaponMaterial> materials = FireMaterials.register();
        List<Item> tabItems = new ArrayList<>();
        tabItems.add(registerItem("witherbone_handle"));
        tabItems.add(registerItem("witherbone_pole"));

        for (WeaponType type : WeaponType.values()) {
            for (WeaponMaterial material : materials) {
                tabItems.add(registerWeapon(material, type));
            }
        }

        Item tabIcon = BuiltInRegistries.ITEM.getValue(id("flamed_dragon_bone_greatsword"));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id(MODID), FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.spartanfire"))
                .icon(() -> new ItemStack(tabIcon))
                .displayItems((parameters, output) -> {
                    for (Item item : tabItems) {
                        if (item instanceof ThrowingWeaponItem throwingWeapon) {
                            output.accept(throwingWeapon.makeTabStack());
                        } else {
                            output.accept(item);
                        }
                    }
                })
                .build());
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    static boolean isLegendary(Item item) {
        return LEGENDARY_WEAPONS.contains(item);
    }

    private static Item registerItem(String path) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(path));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
    }

    private static Item registerWeapon(WeaponMaterial material, WeaponType type) {
        String materialName = material.getMaterialName();
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(materialName + "_" + type.id));
        Item.Properties properties = new Item.Properties().setId(key);
        boolean legendary = switch (materialName) {
            case "flamed_dragon_bone", "iced_dragon_bone", "lightning_dragon_bone" -> true;
            default -> false;
        };
        if (legendary) {
            properties.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        }

        Item weapon = Registry.register(BuiltInRegistries.ITEM, key, type.factory.create(material, properties));
        if (legendary) {
            LEGENDARY_WEAPONS.add(weapon);
        }
        return weapon;
    }

    private enum WeaponType {
        DAGGER("dagger", WeaponFactory.DAGGER),
        PARRYING_DAGGER("parrying_dagger", WeaponFactory.PARRYING_DAGGER),
        LONGSWORD("longsword", WeaponFactory.LONGSWORD),
        KATANA("katana", WeaponFactory.KATANA),
        SABER("saber", WeaponFactory.SABER),
        RAPIER("rapier", WeaponFactory.RAPIER),
        GREATSWORD("greatsword", WeaponFactory.GREATSWORD),
        BATTLE_HAMMER("battle_hammer", WeaponFactory.BATTLE_HAMMER),
        WARHAMMER("warhammer", WeaponFactory.WARHAMMER),
        SPEAR("spear", WeaponFactory.SPEAR),
        HALBERD("halberd", WeaponFactory.HALBERD),
        PIKE("pike", WeaponFactory.PIKE),
        LANCE("lance", WeaponFactory.LANCE),
        LONGBOW("longbow", WeaponFactory.LONGBOW),
        HEAVY_CROSSBOW("heavy_crossbow", WeaponFactory.HEAVY_CROSSBOW),
        THROWING_KNIFE("throwing_knife", WeaponFactory.THROWING_KNIFE),
        TOMAHAWK("tomahawk", WeaponFactory.TOMAHAWK),
        JAVELIN("javelin", WeaponFactory.JAVELIN),
        BOOMERANG("boomerang", WeaponFactory.BOOMERANG),
        BATTLEAXE("battleaxe", WeaponFactory.BATTLEAXE),
        FLANGED_MACE("flanged_mace", WeaponFactory.FLANGED_MACE),
        GLAIVE("glaive", WeaponFactory.GLAIVE),
        QUARTERSTAFF("quarterstaff", WeaponFactory.QUARTERSTAFF),
        SCYTHE("scythe", WeaponFactory.SCYTHE);

        private final String id;
        private final WeaponFunction<? extends Item> factory;

        WeaponType(String id, WeaponFunction<? extends Item> factory) {
            this.id = id;
            this.factory = factory;
        }
    }
}
