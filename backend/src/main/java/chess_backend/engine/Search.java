package chess_backend.engine;

import java.util.List;
import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;

public class Search {

    public record SearchResult(Move bestMove, int score) {}

    /**
     * Finds the best move for the current side to move.
     */
    public static SearchResult findBestMove(Board board, int depth) {
        List<Move> legalMoves = LegalMoveGenerator.generateLegalMoves(board);
        
        if (legalMoves.isEmpty()) {
            // Checkmate or Stalemate
            if (AttackDetector.isInCheck(board, board.getSideToMove())) {
                return new SearchResult(null, -99999); // Checkmate (worst possible score)
            }
            return new SearchResult(null, 0); // Stalemate
        }

        Move bestMove = null;
        int bestScore = board.getSideToMove() == Color.WHITE ? -99999 : 99999;

        for (Move move : legalMoves) {
            Board nextBoard = MoveExecutor.execute(board, move);
            // Recursive call (depth - 1)
            int score = minimax(nextBoard, depth - 1, -100000, 100000, nextBoard.getSideToMove() == Color.WHITE);

            if (board.getSideToMove() == Color.WHITE) {
                if (score > bestScore) {
                    bestScore = score;
                    bestMove = move;
                }
            } else {
                if (score < bestScore) {
                    bestScore = score;
                    bestMove = move;
                }
            }
        }
        return new SearchResult(bestMove, bestScore);
    }

    private static int minimax(Board board, int depth, int alpha, int beta, boolean maximizingPlayer) {
        if (depth == 0) {
            return Evaluator.evaluate(board);
        }

        List<Move> legalMoves = LegalMoveGenerator.generateLegalMoves(board);
        
        if (legalMoves.isEmpty()) {
            if (AttackDetector.isInCheck(board, board.getSideToMove())) {
                // If it's the maximizing player's turn and they are mated, it's terrible.
                // Add depth so the engine prefers faster mates.
                return maximizingPlayer ? -99999 + (10 - depth) : 99999 - (10 - depth);
            }
            return 0; // Stalemate
        }

        if (maximizingPlayer) {
            int maxEval = -99999;
            for (Move move : legalMoves) {
                Board nextBoard = MoveExecutor.execute(board, move);
                int eval = minimax(nextBoard, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break; // Alpha-Beta Pruning
            }
            return maxEval;
        } else {
            int minEval = 99999;
            for (Move move : legalMoves) {
                Board nextBoard = MoveExecutor.execute(board, move);
                int eval = minimax(nextBoard, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break; // Alpha-Beta Pruning
            }
            return minEval;
        }
    }
}