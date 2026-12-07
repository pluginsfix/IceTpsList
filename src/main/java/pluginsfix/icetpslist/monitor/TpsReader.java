package pluginsfix.icetpslist.monitor;

import org.bukkit.Bukkit;
import pluginsfix.icetpslist.domain.TpsSnapshot;
import pluginsfix.icetpslist.domain.TpsStatusEvaluator;
import pluginsfix.icetpslist.text.Messages;

import java.util.Map;

public final class TpsReader {

    private static final double FALLBACK_TPS = 20.0;

    private TpsReader() {
    }

    public static TpsSnapshot capture() {
        double[] tps = Bukkit.getTPS();
        double tps1m = tps.length > 0 ? tps[0] : FALLBACK_TPS;
        double tps5m = tps.length > 1 ? tps[1] : tps1m;
        double tps15m = tps.length > 2 ? tps[2] : tps5m;
        double mspt = Bukkit.getAverageTickTime();
        int online = Bukkit.getOnlinePlayers().size();
        int maxPlayers = Bukkit.getMaxPlayers();
        return new TpsSnapshot(tps1m, tps5m, tps15m, mspt, online, maxPlayers);
    }

    public static Map<String, String> buildPlaceholders(
            TpsSnapshot snapshot,
            TpsStatusEvaluator evaluator,
            Messages messages
    ) {
        String key1m = evaluator.evaluateKey(snapshot.tps1m());
        String key5m = evaluator.evaluateKey(snapshot.tps5m());
        String key15m = evaluator.evaluateKey(snapshot.tps15m());

        return Map.of(
                "tps_1m", evaluator.formatTps(snapshot.tps1m()),
                "tps_5m", evaluator.formatTps(snapshot.tps5m()),
                "tps_15m", evaluator.formatTps(snapshot.tps15m()),
                "mspt", evaluator.formatMspt(snapshot.mspt()),
                "online", Integer.toString(snapshot.onlinePlayers()),
                "max_players", Integer.toString(snapshot.maxPlayers()),
                "status_1m", messages.rawString("statuses." + key1m),
                "status_5m", messages.rawString("statuses." + key5m),
                "status_15m", messages.rawString("statuses." + key15m)
        );
    }
}
