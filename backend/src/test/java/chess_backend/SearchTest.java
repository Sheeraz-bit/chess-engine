package chess_backend;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import chess_backend.engine.Search;
import chess_backend.engine.board.Board;
import chess_backend.engine.utils.FenUtils;

class SearchTest {

    @Test
    void engineFindsFreeQueenCapture() {
        // White pawn on e4, Black queen on d5, Black to move.
        // Black queen is hanging. White should capture it.
        String fen = "rnb1kbnr/pppp1ppp/8/3q4/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 3";
        Board board = FenUtils.fromFen(fen);

        // Run search at depth 2
        Search.SearchResult result = Search.findBestMove(board, 2);

        assertNotNull(result.bestMove());
        
        // The best move should be e4 to d5 (capturing the queen)
        assertEquals(28, result.bestMove().getFrom()); // e4 = 28
        assertEquals(35, result.bestMove().getTo());   // d5 = 35
        
        // White should be up in material
        assertTrue(result.score() > 0, "Score should be positive for White");
    }
}