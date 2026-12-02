package krelox.spartanfire.trait;

import com.github.alexthe666.iceandfire.entity.EntityIceDragon;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

final class IceDragonDamageBonusTrait extends FireWeaponTrait {
    IceDragonDamageBonusTrait() {
        super("ice_dragon_damage_bonus");
    }

    @Override
    protected void applyEffect(ServerLevel level, LivingEntity target, LivingEntity attacker) {
        if (target instanceof EntityIceDragon) {
            target.hurtServer(level, level.damageSources().inFire(), 5.5F + getLevel() * 4);
        }
    }
}
