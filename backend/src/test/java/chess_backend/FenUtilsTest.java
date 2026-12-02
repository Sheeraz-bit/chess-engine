
package chess_backend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import chess_backend.engine.board.Board;
import chess_backend.engine.utils.FenUtils;

class FenUtilsTest {

    @Test
    void startingPositionFenRoundTrip() {

        String expected =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

        Board board = FenUtils.fromFen(expected);
        String actual = FenUtils.toFen(board);

        assertEquals(expected, actual);
    }

    @Test
    void customPositionFenRoundTrip() {

        String expected =
            "r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 5 10";

        Board board = FenUtils.fromFen(expected);
        String actual = FenUtils.toFen(board);

        assertEquals(expected, actual);
    }
}
