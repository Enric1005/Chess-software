package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.StateDeserializer;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class FenStateDeserializer implements StateDeserializer {
    private static final String none = "-";

    @Override
    public State deserialize(String fen) {
        return stateFrom(fen.split(" "));
    }

    private State stateFrom(String[] fields) {
        return new State(
                sideIn(fields[1]),
                castlingRightsIn(fields[2]),
                enPassantTargetIn(fields[3]),
                Integer.parseInt(fields[4]),
                Integer.parseInt(fields[5]));
    }

    private Color sideIn(String field) {
        return field.equals("w") ? Color.White : Color.Black;
    }

    private Set<CastlingRight> castlingRightsIn(String field) {
        if (field.equals(none)) return Set.of();
        Set<CastlingRight> rights = new HashSet<>();
        for (char symbol : field.toCharArray()) {
            rights.add(CastlingRight.fromSymbol(symbol));
        }
        return rights;
    }

    private Optional<Square> enPassantTargetIn(String field) {
        if (field.equals(none)) return Optional.empty();
        return Optional.of(Square.of(field));
    }
}
