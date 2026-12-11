package software.ulpgc.chess.architecture.model;

public record PlayerStats(String playerId, int played, int wins, int draws, int losses, long totalDurationSeconds) {

    public static PlayerStats empty(String playerId) {
        return new PlayerStats(playerId, 0, 0, 0, 0, 0);
    }

    public PlayerStats withGame(Outcome outcome, long durationSeconds) {
        return new PlayerStats(
                playerId,
                played + 1,
                wins + countOf(outcome, Outcome.WIN),
                draws + countOf(outcome, Outcome.DRAW),
                losses + countOf(outcome, Outcome.LOSS),
                totalDurationSeconds + durationSeconds);
    }

    public int winPercentage() {
        if (played == 0) return 0;
        return Math.round(wins * 100f / played);
    }

    public long averageDurationSeconds() {
        if (played == 0) return 0;
        return Math.round((double) totalDurationSeconds / played);
    }

    private static int countOf(Outcome outcome, Outcome counted) {
        return outcome == counted ? 1 : 0;
    }
}
