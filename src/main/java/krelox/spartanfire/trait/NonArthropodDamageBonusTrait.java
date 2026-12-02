package krelox.spartanfire.trait;

import com.github.alexthe666.iceandfire.entity.EntityDeathWorm;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;

final class NonArthropodDamageBonusTrait extends FireWeaponTrait {
    NonArthropodDamageBonusTrait() {
        super("non-arthropod_damage_bonus");
    }

    @Override
    protected void applyEffect(ServerLevel level, LivingEntity target, LivingEntity attacker) {
        if (!startsAttack(attacker)) {
            return;
        }

        if (!target.is(EntityTypeTags.ARTHROPOD)) {
            target.hurtServer(level, level.damageSources().generic(), 5F);
        }
        if (target instanceof EntityDeathWorm) {
            target.hurtServer(level, level.damageSources().generic(), 5F);
        }
    }
}
