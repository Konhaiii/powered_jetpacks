package konhaiii.powered_jetpacks;

import konhaiii.powered_jetpacks.config.ModConfig;
import konhaiii.powered_jetpacks.item.ModItems;
import konhaiii.powered_jetpacks.packet.JetpackPacket;
import konhaiii.powered_jetpacks.sounds.ModSounds;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PoweredJetpacks implements ModInitializer {
	public static final String MOD_ID = "powered_jetpacks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static ModConfig config;
	public static boolean isTrinketsLoaded = false;
	public static boolean isSodiumLoaded = false;

	@Override
	public void onInitialize() {
		if (FabricLoader.getInstance().isModLoaded("trinkets")) {
			isTrinketsLoaded = true;
		}
		if (FabricLoader.getInstance().isModLoaded("sodium")) {
			isSodiumLoaded = true;
		}
		config = ModConfig.loadConfig();
		ModItems.initialize();
		ModSounds.initialize();
		PayloadTypeRegistry.playC2S().register(JetpackPacket.PACKET_ID, JetpackPacket.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(JetpackPacket.PACKET_ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();
			player.server.execute(() -> JetpackPacket.handle(player, payload));
		});
		LOGGER.info("Initialization completed.");
	}
}