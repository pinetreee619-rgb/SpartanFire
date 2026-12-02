package krelox.spartanfire.trait;

import com.github.alexthe666.iceandfire.entity.EntityFireDragon;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

final class FireDragonDamageBonusTrait extends FireWeaponTrait {
    FireDragonDamageBonusTrait() {
        super("fire_dragon_damage_bonus");
    }

    @Override
    protected void applyEffect(ServerLevel level, LivingEntity target, LivingEntity attacker) {
        if (target instanceof EntityFireDragon) {
            target.hurtServer(level, level.damageSources().drown(), 5.5F + getLevel() * 4);
        }
    }
}
