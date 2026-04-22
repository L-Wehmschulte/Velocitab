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
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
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

    private @NonNull RemoteProxyPlayer getRemoteProxyPlayer(PlayerInfo p, RegisteredServer server) {
        RemoteProxyPlayer remoteProxyPlayer = new RemoteProxyPlayer(p.getName(), p.getUniqueId());
        if (server == null) {
            this.plugin.getServer().getServer(p.getServer())
                    .ifPresent(s -> remoteProxyPlayer.setServerConnection(new RemoteProxyServerConnection(remoteProxyPlayer, s)));
        }
        else {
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

    public Optional<Player> getPlayerById(@NotNull UUID uuid) {
        Optional<PlayerInfo> playerInfo = api.getAllPlayers().stream().filter(p -> p.getUniqueId().equals(uuid)).findFirst();
        return playerInfo.map(p -> getRemoteProxyPlayer(p, null));
    }
}
