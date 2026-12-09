package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.events.DomainEvent;
import software.ulpgc.chess.architecture.model.events.GameEnded;
import software.ulpgc.chess.architecture.ports.GameListener;
import software.ulpgc.chess.architecture.ports.MatchArchive;

import java.util.Optional;

public class MatchArchiveListener implements GameListener {
    private final MatchArchive archive;

    public MatchArchiveListener(MatchArchive archive) {
        this.archive = archive;
    }

    @Override
    public void onEvent(Game game, DomainEvent event) {
        if (!(event instanceof GameEnded ended) || game.status() == GameStatus.ABANDONED) return;
        archive.archive(game, Optional.ofNullable(ended.winnerPlayerId()));
    }
}
