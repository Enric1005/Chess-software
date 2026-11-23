package software.ulpgc.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.OriginOccupiedRule;
import software.ulpgc.chess.architecture.domain.Rule;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;

class OriginOccupiedRuleTest {
    private final Rule rule = new OriginOccupiedRule();

    @Test
    void acceptsMoveFromOccupiedSquare() {
        assertThat(rule.check(initial(), move("e2", "e4"))).isTrue();
    }

    @Test
    void rejectsMoveFromEmptySquare() {
        assertThat(rule.check(initial(), move("e4", "e5"))).isFalse();
    }

    @Test
    void explainsTheViolation() {
        assertThat(rule.reason()).isEqualTo("There is no piece on the origin square");
    }
}
