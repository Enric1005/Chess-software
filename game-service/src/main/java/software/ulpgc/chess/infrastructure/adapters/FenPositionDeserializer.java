package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.ports.BoardDeserializer;
import software.ulpgc.chess.architecture.ports.PositionDeserializer;
import software.ulpgc.chess.architecture.ports.StateDeserializer;

public class FenPositionDeserializer implements PositionDeserializer {
    private final BoardDeserializer boardDeserializer;
    private final StateDeserializer stateDeserializer;

    public FenPositionDeserializer(BoardDeserializer boardDeserializer, StateDeserializer stateDeserializer) {
        this.boardDeserializer = boardDeserializer;
        this.stateDeserializer = stateDeserializer;
    }

    @Override
    public Position deserialize(String fen) {
        return new Position(boardDeserializer.deserialize(fen), stateDeserializer.deserialize(fen));
    }
}
