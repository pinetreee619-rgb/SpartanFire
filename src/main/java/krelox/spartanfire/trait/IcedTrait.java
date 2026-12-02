package krelox.spartanfire.trait;

import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

final class IcedTrait extends FireWeaponTrait {
    IcedTrait() {
        super("iced");
    }

    @Override
    protected void applyEffect(ServerLevel level, LivingEntity target, LivingEntity attacker) {
        int duration = 100 + getLevel() * 100;
        EntityDataProvider.getCapability(target).ifPresent(data -> data.frozenData.setFrozen(target, duration));
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, duration, 2));
    }
}
