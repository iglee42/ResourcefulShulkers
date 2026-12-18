package fr.iglee42.resourcefulshulkers.client;

import com.mojang.blaze3d.platform.InputConstants;
import fr.iglee42.resourcefulshulkers.RSIds;
import fr.iglee42.resourcefulshulkers.config.RSClientConfig;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RSIds.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class RSKeymappings {

    public static final String RS_CATEGORY = "key." + RSIds.MODID + ".category";

    public static final KeyMapping TOGGLE_AURA_BAR = new KeyMapping("key." + RSIds.MODID + ".toggle_aura_bar", InputConstants.UNKNOWN.getValue(), RS_CATEGORY);

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_AURA_BAR);
    }

    @Mod.EventBusSubscriber(modid = RSIds.MODID, value = Dist.CLIENT)
    public static class Forge {
        @SubscribeEvent
        public static void clientTick(TickEvent.ClientTickEvent event){
            if (!event.phase.equals(TickEvent.Phase.END))
                return;
            if (TOGGLE_AURA_BAR.consumeClick()){
                RSClientConfig.SHOW_AURA_BAR.set(!RSClientConfig.SHOW_AURA_BAR.get());
                RSClientConfig.SPEC.save();
            }
        }
    }
}
