
package chess_backend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import chess_backend.engine.MoveGenerator;
import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;

class MoveGeneratorTest {

    @Test
    void knightMovesFromStartingPosition() {

        Board board = new Board();

        // White knight on b1 (square 1)
        long moves = MoveGenerator.generateKnightMoves(
                board, 1, Color.WHITE);

        // Only a3 and c3 are available initially.
        long expected = (1L << 16) | (1L << 18);

        assertEquals(expected, moves);
    }

    @Test
    void knightMovesFromCenter() {

        Board board = new Board();
        board.clear();

        // Knight on d4 (square 27)
        long moves = MoveGenerator.generateKnightMoves(
                board, 27, Color.WHITE);

        // A knight in the center has 8 possible moves.
        assertEquals(8, Long.bitCount(moves));
    }
}
