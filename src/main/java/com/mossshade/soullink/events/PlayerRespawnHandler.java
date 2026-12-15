package com.mossshade.soullink.events;

import com.mossshade.soullink.Constants;
import com.mossshade.soullink.Soullink;
import com.mossshade.soullink.pool.PoolAPI;
import com.mossshade.soullink.utils.LocalizedText;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;

public class PlayerRespawnHandler {

	public static void register(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        try (ServerLevel level = newPlayer.level()) {
			MinecraftServer server = level.getServer();

            server.getPlayerList().broadcastSystemMessage(LocalizedText.getTranslatableWithFallback(Constants.RESPAWN_RESET_MESSAGE), true);
			PoolAPI.get(newPlayer).reset();
        } catch (IOException e) {
            Soullink.LOGGER.error("Failed to reset player pool", e);
            throw new RuntimeException(e);
        }
    }

}
