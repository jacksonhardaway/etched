package gg.moonflower.etched.core;

import gg.moonflower.etched.api.record.PlayableRecord;
import gg.moonflower.etched.core.registry.EtchedComponents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class EtchedClientEvents {

    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            Item.TooltipContext context = tooltipContext;
            TooltipFlag flag = TooltipFlag.Default.NORMAL;
            TooltipDisplay display = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
            stack.addToTooltip(EtchedComponents.ALBUM_COVER.get(), context, display, lines::add, flag);
            stack.addToTooltip(EtchedComponents.MUSIC_LABEL.get(), context, display, lines::add, flag);
            stack.addToTooltip(EtchedComponents.PLAYING_RECORD.get(), context, display, lines::add, flag);
            PlayableRecord.addToTooltip(stack, context, lines::add);
            stack.addToTooltip(EtchedComponents.PAUSED.get(), context, display, lines::add, flag);
        });
    }
}
