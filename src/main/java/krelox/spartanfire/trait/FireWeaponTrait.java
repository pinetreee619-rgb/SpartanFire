package krelox.spartanfire.trait;

import com.oblivioussp.spartanweaponry.api.WeaponMaterial;
import com.oblivioussp.spartanweaponry.api.WeaponTraits;
import com.oblivioussp.spartanweaponry.api.trait.IRangedTraitCallback;
import com.oblivioussp.spartanweaponry.api.trait.MeleeCallbackWeaponTrait;
import com.oblivioussp.spartanweaponry.api.trait.WeaponTrait;
import com.oblivioussp.spartanweaponry.util.WeaponType;
import krelox.spartanfire.SpartanFire;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class FireWeaponTrait extends MeleeCallbackWeaponTrait implements IRangedTraitCallback {
    private static final String PROJECTILE_TAG = "spartanfire:ranged/";

    protected FireWeaponTrait(String type) {
        super(type, SpartanFire.MODID, TraitQuality.POSITIVE);
        setUniversal();
    }

    public static void register(List<WeaponMaterial> materials) {
        register(new IceDragonDamageBonusTrait(), 1);
        register(new IceDragonDamageBonusTrait(), 2);
        register(new FireDragonDamageBonusTrait(), 1);
        register(new FireDragonDamageBonusTrait(), 2);
        register(new FlamedTrait().setMagnitude(5), 1);
        register(new FlamedTrait().setMagnitude(15), 2);
        register(new IcedTrait(), 1);
        register(new IcedTrait(), 2);
        register(new ShockedTrait(), 0);
        register(new NonArthropodDamageBonusTrait(), 0);
        register(new PoisonedTrait(), 0);

        Map<String, WeaponMaterial> byProjectileTag = materials.stream().collect(Collectors.toUnmodifiableMap(
                FireWeaponTrait::projectileTag, Function.identity()));
        // Throwing weapons already call melee traits. Arrows and bolts only provide a launch callback.
        ServerLivingEntityEvents.AFTER_DAMAGE.register((target, source, baseDamage, damage, blocked) -> {
            if (!blocked && damage > 0) {
                applyProjectileEffects(byProjectileTag, target, source);
            }
        });
        // AFTER_DAMAGE excludes killing blows.
        ServerLivingEntityEvents.AFTER_DEATH.register((target, source) -> applyProjectileEffects(byProjectileTag, target, source));
    }

    private static void applyProjectileEffects(Map<String, WeaponMaterial> byProjectileTag, LivingEntity target, DamageSource source) {
        if (!(source.getDirectEntity() instanceof AbstractArrow arrow) || !(source.getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        for (String tag : arrow.entityTags()) {
            WeaponMaterial material = byProjectileTag.get(tag);
            if (material == null) {
                continue;
            }
            for (WeaponTrait trait : material.getBonusTraits(WeaponType.RANGED)) {
                if (trait instanceof FireWeaponTrait fireTrait) {
                    fireTrait.onHitEntity(material, ItemStack.EMPTY, target, attacker, arrow);
                }
            }
            return;
        }
    }

    private static void register(WeaponTrait trait, int level) {
        trait.setLevel(level);
        Registry.register(WeaponTraits.TRAIT_REGISTRY, SpartanFire.id(traitId(trait.getType(), level)), trait);
    }

    private static String traitId(String type, int level) {
        return level == 0 ? type : type + "_" + level;
    }

    private static String projectileTag(WeaponMaterial material) {
        return PROJECTILE_TAG + material.getMaterialName();
    }

    @Override
    public final Optional<IRangedTraitCallback> getRangedCallback() {
        return Optional.of(this);
    }

    @Override
    public final void onProjectileSpawn(WeaponMaterial material, AbstractArrow projectile) {
        projectile.entityTags().add(projectileTag(material));
    }

    @Override
    public final void onHitEntity(WeaponMaterial material, ItemStack stack, LivingEntity target, LivingEntity attacker, Entity projectile) {
        if (target.level() instanceof ServerLevel level) {
            applyEffect(level, target, attacker);
        }
    }

    protected abstract void applyEffect(ServerLevel level, LivingEntity target, LivingEntity attacker);

    protected static void knockBack(LivingEntity target, LivingEntity attacker) {
        target.knockback(1, attacker.getX() - target.getX(), attacker.getZ() - target.getZ(),
                attacker.damageSources().mobAttack(attacker), 0);
    }

    protected static boolean startsAttack(LivingEntity attacker) {
        return !(attacker instanceof Player player) || player.getSwingAnimation(0.0F) <= 0.2;
    }

    @Override
    protected final void addTooltipTitle(ItemStack stack, List<Component> tooltip, ChatFormatting... formatting) {
        MutableComponent title = Component.literal("- ").withStyle(formatting)
                .append(Component.translatable("tooltip.spartanfire.trait." + getType()));
        if (getLevel() != 0) {
            title.append(" ").append(Component.translatable("enchantment.level." + getLevel()));
        }
        tooltip.add(title);
    }

    @Override
    protected final void addTooltipDescription(ItemStack stack, List<Component> tooltip) {
        String key = "tooltip.spartanfire.trait." + traitId(getType(), getLevel()) + ".desc";
        tooltip.add(tooltipIndent().append(Component.translatable(key).withStyle(DESCRIPTION_FORMAT)));
    }
}
