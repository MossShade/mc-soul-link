package com.mossshade.soullink.utility;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.GameType;

import java.util.UUID;

public class TestPlayerFactory {

    private TestPlayerFactory() {

    }

    public static TestPlayer create(ServerLevel level, String username) {
        var server = level.getServer();

        GameProfile profile = new GameProfile(UUID.randomUUID(), username);

        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);

        ServerPlayer player = new ServerPlayer(server, level, profile, cookie.clientInformation());

        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        EmbeddedChannel channel = new EmbeddedChannel(connection);

        server.getPlayerList().placeNewPlayer(connection, player, cookie);

        ServerGamePacketListenerImpl listener = player.connection;
        listener.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());

        player.setGameMode(GameType.SURVIVAL);

        return new TestPlayer(player, connection, channel);
    }

    public record TestPlayer(ServerPlayer player, Connection connection, EmbeddedChannel channel) implements AutoCloseable {

        @Override
        public void close() {
            player.connection.disconnect(Component.literal("Test finished"));
            channel.finishAndReleaseAll();
        }
    }
}
