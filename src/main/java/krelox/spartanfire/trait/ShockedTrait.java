package krelox.spartanfire.trait;

import com.github.alexthe666.iceandfire.event.ServerEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;

final class ShockedTrait extends FireWeaponTrait {
    ShockedTrait() {
        super("shocked");
    }

    @Override
    protected void applyEffect(ServerLevel level, LivingEntity target, LivingEntity attacker) {
        knockBack(target, attacker);
        if (!startsAttack(attacker)) {
            return;
        }

        LightningBolt lightning = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.MOB_SUMMONED);
        if (lightning != null) {
            lightning.entityTags().add(ServerEvents.BOLT_DONT_DESTROY_LOOT);
            lightning.entityTags().add(attacker.getStringUUID());
            lightning.snapTo(target.position());
            level.addFreshEntity(lightning);
        }
    }
}
