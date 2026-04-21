package net.william278.velocitab.player;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.PluginMessageEncoder;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class RemoteProxyServerConnection implements ServerConnection {

    private final RegisteredServer currentServer;

    private final Optional<RegisteredServer> lastServer;

    private final Player player;

    public RemoteProxyServerConnection(Player player, RegisteredServer currentServer) {
        this.player = player;
        this.currentServer = currentServer;
        this.lastServer = Optional.empty();
    }

    public RemoteProxyServerConnection(Player player, RegisteredServer currentServer, RegisteredServer lastServer) {
        this.player = player;
        this.currentServer = currentServer;
        this.lastServer = Optional.of(lastServer);
    }

    @Override
    public RegisteredServer getServer() {
        return currentServer;
    }

    @Override
    public Optional<RegisteredServer> getPreviousServer() {
        return lastServer;
    }

    @Override
    public ServerInfo getServerInfo() {
        return currentServer.getServerInfo();
    }

    @Override
    public Player getPlayer() {
        return this.player;
    }

    @Override
    public boolean sendPluginMessage(@NotNull ChannelIdentifier identifier, byte @NotNull [] data) {
        return false;
    }

    @Override
    public boolean sendPluginMessage(@NotNull ChannelIdentifier identifier, @NotNull PluginMessageEncoder dataEncoder) {
        return false;
    }
}
