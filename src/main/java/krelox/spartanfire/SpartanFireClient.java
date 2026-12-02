package krelox.spartanfire;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class SpartanFireClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, context, flags, lines) -> {
            if (SpartanFire.isLegendary(stack.getItem())) {
                lines.add(Math.min(1, lines.size()), Component.translatable("item.iceandfire.legendary_weapon.desc")
                        .withStyle(ChatFormatting.GOLD));
            }
        });
    }
}
