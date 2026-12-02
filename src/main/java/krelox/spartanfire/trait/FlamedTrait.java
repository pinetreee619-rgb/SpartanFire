package krelox.spartanfire.trait;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

final class FlamedTrait extends FireWeaponTrait {
    FlamedTrait() {
        super("flamed");
    }

    @Override
    protected void applyEffect(ServerLevel level, LivingEntity target, LivingEntity attacker) {
        target.igniteForSeconds(getMagnitude());
        knockBack(target, attacker);
    }
}
