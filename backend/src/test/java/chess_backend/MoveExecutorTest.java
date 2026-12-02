package chess_backend;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import chess_backend.engine.Move;
import chess_backend.engine.Move;
import chess_backend.engine.MoveExecutor;
import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;
import chess_backend.engine.utils.FenUtils;

class MoveExecutorTest {

    @Test
    void simplePawnMoveUpdatesFen() {
        String startFen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

        Board board = FenUtils.fromFen(startFen);
        // e2 -> e4  (e2=12, e4=28)
        Move m = new Move(12, 28);
        Board after = MoveExecutor.execute(board, m);

        String expected = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1";
        assertEquals(expected, FenUtils.toFen(after));
    }

    @Test
    void captureRemovesEnemyPiece() {
        // White pawn e4 (28) can capture black pawn on d5 (35)
        String fen = "rnbqkbnr/ppp1pppp/8/3p4/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 3";

        Board board = FenUtils.fromFen(fen);
        Move m = new Move(28, 35); // exd5
        Board after = MoveExecutor.execute(board, m);

        String expected = "rnbqkbnr/ppp1pppp/8/3P4/8/8/PPPP1PPP/RNBQKBNR b KQkq - 0 3";
        assertEquals(expected, FenUtils.toFen(after));
    }

    @Test
    void sideToMoveFlips() {
        String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        Board board = FenUtils.fromFen(fen);

        MoveExecutor.apply(board, new Move(12, 28)); // e2e4
        assertEquals(Color.BLACK, board.getSideToMove());

        MoveExecutor.apply(board, new Move(52, 36)); // e7e5
        assertEquals(Color.WHITE, board.getSideToMove());
    }

    @Test
    void fullmoveNumberIncrementsAfterBlackMoves() {
        String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        Board board = FenUtils.fromFen(fen);

        MoveExecutor.apply(board, new Move(12, 28)); // e2e4
        assertEquals(1, board.getFullmoveNumber());

        MoveExecutor.apply(board, new Move(52, 36)); // e7e5
        assertEquals(2, board.getFullmoveNumber());
    }

    @Test
    void copyIsIndependent() {
        String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        Board board = FenUtils.fromFen(fen);
        String before = FenUtils.toFen(board);

        Board copy = board.copy();
        MoveExecutor.apply(copy, new Move(12, 28));

        // Original must be unchanged
        assertEquals(before, FenUtils.toFen(board));
        assertNotEquals(before, FenUtils.toFen(copy));
    }
}