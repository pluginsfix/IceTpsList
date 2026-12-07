package pluginsfix.icetpslist.domain;

public record TpsSnapshot(
        double tps1m,
        double tps5m,
        double tps15m,
        double mspt,
        int onlinePlayers,
        int maxPlayers
) {
}
