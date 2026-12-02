package krelox.spartanfire.trait;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

final class PoisonedTrait extends FireWeaponTrait {
    PoisonedTrait() {
        super("poisoned");
    }

    @Override
    protected void applyEffect(ServerLevel level, LivingEntity target, LivingEntity attacker) {
        target.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 2));
    }
}
