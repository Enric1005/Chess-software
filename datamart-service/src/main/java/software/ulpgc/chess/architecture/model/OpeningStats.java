package software.ulpgc.chess.architecture.model;

public record OpeningStats(String opening, int played, int whiteWins, int draws, int blackWins) {

    public static OpeningStats empty(String opening) {
        return new OpeningStats(opening, 0, 0, 0, 0);
    }

    public OpeningStats withGame(GameResult result) {
        return new OpeningStats(
                opening,
                played + 1,
                whiteWins + countOf(result, GameResult.WHITE_WINS),
                draws + countOf(result, GameResult.DRAW),
                blackWins + countOf(result, GameResult.BLACK_WINS));
    }

    private static int countOf(GameResult result, GameResult counted) {
        return result == counted ? 1 : 0;
    }
}
