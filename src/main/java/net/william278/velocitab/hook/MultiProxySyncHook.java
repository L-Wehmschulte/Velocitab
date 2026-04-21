package net.william278.velocitab.hook;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.william278.velocitab.Velocitab;
import net.william278.velocitab.player.RemoteProxyPlayer;
import net.william278.velocitab.player.RemoteProxyServerConnection;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import top.timeblog.multiproxysync.api.*;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class MultiProxySyncHook extends Hook {

    private final MultiProxySyncAPI api;
    private final Logger logger;

    public MultiProxySyncHook(@NotNull Velocitab plugin) {
        super(plugin, "MultiProxySync");
        this.api = MultiProxySyncProvider.get();
        this.logger = plugin.getLogger();
    }

    public int getTotalPlayerCount() {
        return api.getAllPlayerCount();
    }

    public Set<Player> getPlayersForServer(RegisteredServer server) {
        return api.getPlayersByProxy().getOrDefault(server.getServerInfo().getName(), new HashSet<>())
                .stream().map(p -> getRemoteProxyPlayer(p, server))
                .collect(Collectors.toSet());
    }

    private static @NonNull RemoteProxyPlayer getRemoteProxyPlayer(PlayerInfo p, RegisteredServer server) {
        RemoteProxyPlayer remoteProxyPlayer = new RemoteProxyPlayer(p.getName(), p.getUniqueId());
        if (server != null) {
            remoteProxyPlayer.setServerConnection(new RemoteProxyServerConnection(remoteProxyPlayer, server));
        }
        return remoteProxyPlayer;
    }

    public Set<Player> getAllPlayers() {
        return api.getAllPlayers()
                .stream().map(p -> {
                    var server = plugin.getServer().getServer(p.getServer());
                    return getRemoteProxyPlayer(p, server.orElse(null));
                })
                .collect(Collectors.toSet());
    }
}
