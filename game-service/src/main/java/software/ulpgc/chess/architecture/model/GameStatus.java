package software.ulpgc.chess.architecture.model;

public enum GameStatus {
    WAITING, IN_PROGRESS, CHECKMATE, STALEMATE, DRAW, RESIGNED, ABANDONED, TIMEOUT;

    public boolean isFinished() {
        return this != WAITING && this != IN_PROGRESS;
    }
}
