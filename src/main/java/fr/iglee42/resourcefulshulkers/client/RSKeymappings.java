package fr.iglee42.resourcefulshulkers.client;

import com.mojang.blaze3d.platform.InputConstants;
import fr.iglee42.resourcefulshulkers.RSIds;
import fr.iglee42.resourcefulshulkers.config.RSClientConfig;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = RSIds.MODID, value = Dist.CLIENT)
public class RSKeymappings {

    public static final String RS_CATEGORY = "key." + RSIds.MODID + ".category";

    public static final KeyMapping TOGGLE_AURA_BAR = new KeyMapping("key." + RSIds.MODID + ".toggle_aura_bar", InputConstants.UNKNOWN.getValue(), RS_CATEGORY);

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_AURA_BAR);
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event){
        if (TOGGLE_AURA_BAR.consumeClick()){
            RSClientConfig.SHOW_AURA_BAR.set(!RSClientConfig.SHOW_AURA_BAR.getAsBoolean());
            RSClientConfig.SPEC.save();
        }
    }
}
