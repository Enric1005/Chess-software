package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.events.DomainEvent;
import software.ulpgc.chess.architecture.model.events.GameCreated;
import software.ulpgc.chess.architecture.model.events.GameEnded;
import software.ulpgc.chess.architecture.model.events.MoveMade;
import software.ulpgc.chess.architecture.model.events.PlayerJoined;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.GameListener;
import software.ulpgc.chess.architecture.ports.PositionSerializer;

import java.util.List;

public class GameEvents {
    private final List<GameListener> listeners;
    private final Clock clock;
    private final PositionSerializer positionSerializer;

    public GameEvents(List<GameListener> listeners, Clock clock, PositionSerializer positionSerializer) {
        this.listeners = List.copyOf(listeners);
        this.clock = clock;
        this.positionSerializer = positionSerializer;
    }

    public void gameCreated(Game game) {
        notifyListeners(game, new GameCreated(game.id(), game.whitePlayerId(), clock.now()));
    }

    public void playerJoined(Game game, String player) {
        notifyListeners(game, new PlayerJoined(game.id(), player, clock.now()));
    }

    public void moveMade(Game game, String player, Move move) {
        notifyListeners(game, new MoveMade(game.id(), player, move.from().notation(), move.to().notation(),
                promotionOf(move), positionSerializer.serialize(game.position()), clock.now()));
        if (game.status().isFinished()) gameEnded(game, winnerAfterMoveBy(game, player));
    }

    public void gameEnded(Game game, String winnerPlayerId) {
        notifyListeners(game, new GameEnded(game.id(), game.status().name(), winnerPlayerId, clock.now()));
    }

    private void notifyListeners(Game game, DomainEvent event) {
        for (GameListener listener : listeners) {
            listener.onEvent(game, event);
        }
    }

    private String promotionOf(Move move) {
        if (move.promotion().isEmpty()) return null;
        return String.valueOf(move.promotion().get().symbol());
    }

    private String winnerAfterMoveBy(Game game, String player) {
        return game.status() == GameStatus.CHECKMATE ? player : null;
    }
}
