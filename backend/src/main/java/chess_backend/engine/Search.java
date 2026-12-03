package chess_backend.engine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;

public class Search {

    public record SearchResult(Move move, int score) {}

    /**
     * Returns the Top N best moves for the current side to move.
     */
    public static List<SearchResult> findTopMoves(Board board, int depth, int numMoves) {
        List<Move> legalMoves = LegalMoveGenerator.generateLegalMoves(board);
        List<SearchResult> results = new ArrayList<>();
        
        if (legalMoves.isEmpty()) return results;

        boolean isWhite = board.getSideToMove() == Color.WHITE;

        // Evaluate all root moves
        for (Move move : legalMoves) {
            Board nextBoard = MoveExecutor.execute(board, move);
            int score = minimax(nextBoard, depth - 1, -100000, 100000, !isWhite);
            results.add(new SearchResult(move, score));
        }

        // Sort based on who is playing
        if (isWhite) {
            results.sort((a, b) -> Integer.compare(b.score(), a.score())); // Descending
        } else {
            results.sort((a, b) -> Integer.compare(a.score(), b.score())); // Ascending
        }

        // Return top N
        return results.subList(0, Math.min(numMoves, results.size()));
    }

    private static int minimax(Board board, int depth, int alpha, int beta, boolean maximizingPlayer) {
        if (depth == 0) {
            return Evaluator.evaluate(board);
        }

        List<Move> legalMoves = LegalMoveGenerator.generateLegalMoves(board);
        
        if (legalMoves.isEmpty()) {
            if (AttackDetector.isInCheck(board, board.getSideToMove())) {
                return maximizingPlayer ? -99999 + (10 - depth) : 99999 - (10 - depth);
            }
            return 0; 
        }

        if (maximizingPlayer) {
            int maxEval = -99999;
            for (Move move : legalMoves) {
                Board nextBoard = MoveExecutor.execute(board, move);
                int eval = minimax(nextBoard, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break; 
            }
            return maxEval;
        } else {
            int minEval = 99999;
            for (Move move : legalMoves) {
                Board nextBoard = MoveExecutor.execute(board, move);
                int eval = minimax(nextBoard, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break; 
            }
            return minEval;
        }
    }
}