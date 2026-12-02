package krelox.spartanfire;

import com.github.alexthe666.iceandfire.item.DragonSteelTier;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.oblivioussp.spartanweaponry.api.WeaponMaterial;
import com.oblivioussp.spartanweaponry.api.tags.ModWeaponTraitTags;
import dev.vladeezyy.rampart.server.item.CustomToolMaterial;
import krelox.spartanfire.trait.FireWeaponTrait;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.List;

final class FireMaterials {
    private FireMaterials() {}

    static List<WeaponMaterial> register() {
        var bone = IafItemRegistry.DRAGONBONE_TOOL_MATERIAL;
        var chitin = IafItemRegistry.MYRMEX_CHITIN_TOOL_MATERIAL;
        TagKey<Item> boneRepair = bone.getRepairItems();
        TagKey<Item> desertRepair = IafItemRegistry.repairs("myrmexdesert");
        TagKey<Item> jungleRepair = IafItemRegistry.repairs("myrmexjungle");
        List<WeaponMaterial> materials = List.of(
                material("dragon_bone", bone, boneRepair),
                material("flamed_dragon_bone", IafItemRegistry.FIRE_DRAGONBONE_TOOL_MATERIAL, boneRepair),
                material("iced_dragon_bone", IafItemRegistry.ICE_DRAGONBONE_TOOL_MATERIAL, boneRepair),
                material("lightning_dragon_bone", IafItemRegistry.LIGHTNING_DRAGONBONE_TOOL_MATERIAL, boneRepair),
                material("desert_myrmex_chitin", chitin, desertRepair),
                material("desert_myrmex_stinger", chitin, desertRepair),
                material("jungle_myrmex_chitin", chitin, jungleRepair),
                material("jungle_myrmex_stinger", chitin, jungleRepair),
                material("fire_dragonsteel", DragonSteelTier.DRAGONSTEEL_TIER_FIRE),
                material("ice_dragonsteel", DragonSteelTier.DRAGONSTEEL_TIER_ICE),
                material("lightning_dragonsteel", DragonSteelTier.DRAGONSTEEL_TIER_LIGHTNING)
        );
        FireWeaponTrait.register(materials);
        return materials;
    }

    private static WeaponMaterial material(String name, CustomToolMaterial tier) {
        return material(name, tier, tier.getRepairItems());
    }

    private static WeaponMaterial material(String name, CustomToolMaterial tier, TagKey<Item> repair) {
        return new WeaponMaterial(name, SpartanFire.MODID, tier.toolMaterial(), repair,
                ModWeaponTraitTags.create(SpartanFire.MODID, name)) {
            @Override
            public TagKey<Block> getIncorrectBlocksForDrops() {
                return tier.getIncorrectBlocksForDrops();
            }
        };
    }
}
