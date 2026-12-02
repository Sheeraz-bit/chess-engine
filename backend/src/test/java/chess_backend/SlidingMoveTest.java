
package chess_backend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import chess_backend.engine.MoveGenerator;
import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;

class SlidingMoveTest {

    @Test
    void bishopBlockedByOwnPawns() {
        Board board = new Board();

        // Bishop at c1 (square 2)
        long moves = MoveGenerator.generateBishopMoves(
                board, 2, Color.WHITE);

        assertEquals(0, Long.bitCount(moves));
    }

    @Test
    void rookBlockedByOwnPawns() {
        Board board = new Board();

        // Rook at a1 (square 0)
        long moves = MoveGenerator.generateRookMoves(
                board, 0, Color.WHITE);

        assertEquals(0, Long.bitCount(moves));
    }

    @Test
    void queenCombinesBishopAndRookMoves() {
        Board board = new Board();
        board.clear();

        long moves = MoveGenerator.generateQueenMoves(
                board, 27, Color.WHITE);

        assertEquals(27, Long.bitCount(moves));
    }
}
