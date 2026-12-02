package chess_backend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import chess_backend.engine.LegalMoveGenerator;
import chess_backend.engine.Move;
import chess_backend.engine.MoveExecutor;
import chess_backend.engine.board.Board;
import chess_backend.engine.utils.FenUtils;

class PerftTest {

    private static final String START =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    @Test
    void perftDepth1() {
        assertEquals(20, perft(FenUtils.fromFen(START), 1));
    }

    @Test
    void perftDepth2() {
        assertEquals(400, perft(FenUtils.fromFen(START), 2));
    }

    @Test
    void perftDepth3() {
        assertEquals(8902, perft(FenUtils.fromFen(START), 3));
    }

    // Known "Kiwipete" perft position
    @Test
    void perftKiwipeteDepth1() {
        String kiwipete = "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";
        assertEquals(48, perft(FenUtils.fromFen(kiwipete), 1));
    }

    private long perft(Board board, int depth) {
        if (depth == 0) return 1;
        List<Move> moves = LegalMoveGenerator.generateLegalMoves(board);
        if (depth == 1) return moves.size();

        long nodes = 0;
        for (Move m : moves) {
            Board next = MoveExecutor.execute(board, m);
            nodes += perft(next, depth - 1);
        }
        return nodes;
    }
}