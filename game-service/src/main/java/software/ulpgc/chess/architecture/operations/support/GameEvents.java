package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.events.GameEnded;
import software.ulpgc.chess.architecture.model.events.MoveMade;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.MatchArchive;
import software.ulpgc.chess.architecture.ports.PositionSerializer;

public class GameEvents {
    private final EventPublisher events;
    private final MatchArchive archive;
    private final Clock clock;
    private final PositionSerializer positionSerializer;

    public GameEvents(EventPublisher events, MatchArchive archive, Clock clock, PositionSerializer positionSerializer) {
        this.events = events;
        this.archive = archive;
        this.clock = clock;
        this.positionSerializer = positionSerializer;
    }

    public void moveMade(Game game, String player, Move move) {
        events.publish(new MoveMade(game.id(), player, move.from().notation(), move.to().notation(),
                promotionOf(move), positionSerializer.serialize(game.position()), clock.now()));
        if (game.status().isFinished()) gameEnded(game, winnerAfterMoveBy(game, player));
    }

    public void gameEnded(Game game, String winnerPlayerId) {
        archive.archive(game);
        events.publish(new GameEnded(game.id(), game.status().name(), winnerPlayerId, clock.now()));
    }

    private String promotionOf(Move move) {
        if (move.promotion().isEmpty()) return null;
        return String.valueOf(move.promotion().get().symbol());
    }

    private String winnerAfterMoveBy(Game game, String player) {
        return game.status() == GameStatus.CHECKMATE ? player : null;
    }
}
