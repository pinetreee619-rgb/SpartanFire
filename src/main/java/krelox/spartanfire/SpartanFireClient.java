package krelox.spartanfire;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class SpartanFireClient implements ClientModInitializer {
    private static final Identifier LEGENDARY_TOOLTIP_PHASE = SpartanFire.id("legendary_tooltip");

    @Override
    public void onInitializeClient() {
        // Spartan Weaponry also inserts its oil hint after the name in the default phase.
        ItemTooltipCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, LEGENDARY_TOOLTIP_PHASE);
        ItemTooltipCallback.EVENT.register(LEGENDARY_TOOLTIP_PHASE, (stack, context, flags, lines) -> {
            if (SpartanFire.isLegendary(stack.getItem())) {
                lines.add(Math.min(1, lines.size()), Component.translatable("item.iceandfire.legendary_weapon.desc")
                        .withStyle(ChatFormatting.GOLD));
            }
        });
    }
}
