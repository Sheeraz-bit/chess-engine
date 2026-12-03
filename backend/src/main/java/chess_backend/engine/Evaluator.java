package chess_backend.engine;

import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;
import chess_backend.engine.pieces.PieceType;

public class Evaluator {

    // Standard piece values
    private static final int PAWN_VAL = 100;
    private static final int KNIGHT_VAL = 320;
    private static final int BISHOP_VAL = 330;
    private static final int ROOK_VAL = 500;
    private static final int QUEEN_VAL = 900;

    // Simple piece-square tables (from White's perspective, a1 = index 0)
    private static final int[] PAWN_TABLE = {
             0,  0,  0,  0,  0,  0,  0,  0,
            50, 50, 50, 50, 50, 50, 50, 50,
            10, 10, 20, 30, 30, 20, 10, 10,
             5,  5, 10, 25, 25, 10,  5,  5,
             0,  0,  0, 20, 20,  0,  0,  0,
             5, -5,-10,  0,  0,-10, -5,  5,
             5, 10, 10,-20,-20, 10, 10,  5,
             0,  0,  0,  0,  0,  0,  0,  0
    };

    private static final int[] KNIGHT_TABLE = {
            -50,-40,-30,-30,-30,-30,-40,-50,
            -40,-20,  0,  0,  0,  0,-20,-40,
            -30,  0, 10, 15, 15, 10,  0,-30,
            -30,  5, 15, 20, 20, 15,  5,-30,
            -30,  0, 15, 20, 20, 15,  0,-30,
            -30,  5, 10, 15, 15, 10,  5,-30,
            -40,-20,  0,  5,  5,  0,-20,-40,
            -50,-40,-30,-30,-30,-30,-40,-50
    };

    private static final int[] BISHOP_TABLE = {
            -20,-10,-10,-10,-10,-10,-10,-20,
            -10,  0,  0,  0,  0,  0,  0,-10,
            -10,  0,  5, 10, 10,  5,  0,-10,
            -10,  5,  5, 10, 10,  5,  5,-10,
            -10,  0, 10, 10, 10, 10,  0,-10,
            -10, 10, 10, 10, 10, 10, 10,-10,
            -10,  5,  0,  0,  0,  0,  5,-10,
            -20,-10,-10,-10,-10,-10,-10,-20
    };

    private static final int[] KING_TABLE = {
            -30,-40,-40,-50,-50,-40,-40,-30,
            -30,-40,-40,-50,-50,-40,-40,-30,
            -30,-40,-40,-50,-50,-40,-40,-30,
            -30,-40,-40,-50,-50,-40,-40,-30,
            -20,-30,-30,-40,-40,-30,-30,-20,
            -10,-20,-20,-20,-20,-20,-20,-10,
             20, 20,  0,  0,  0,  0, 20, 20,
             20, 30, 10,  0,  0, 10, 30, 20
    };

    /**
     * Evaluates the board. 
     * Positive = White is winning. Negative = Black is winning.
     */
    public static int evaluate(Board board) {
        int score = 0;

        for (PieceType piece : PieceType.values()) {
            long whiteBB = board.getBitboard(Color.WHITE, piece);
            long blackBB = board.getBitboard(Color.BLACK, piece);
            
            // Material
            int val = getPieceValue(piece);
            score += Long.bitCount(whiteBB) * val;
            score -= Long.bitCount(blackBB) * val;

            // Piece-Square Tables
            score += evaluateTable(whiteBB, getTable(piece), false);
            score -= evaluateTable(blackBB, getTable(piece), true);
        }

        // Small bonus for side to move
        score += board.getSideToMove() == Color.WHITE ? 10 : -10;

        return score;
    }

    private static int evaluateTable(long bitboard, int[] table, boolean isBlack) {
        int score = 0;
        while (bitboard != 0) {
            int sq = Long.numberOfTrailingZeros(bitboard);
            bitboard &= bitboard - 1;
            
            // For black, flip the board vertically so tables match
            int tableIndex = isBlack ? (sq ^ 56) : sq; 
            score += table[tableIndex];
        }
        return score;
    }

    private static int getPieceValue(PieceType piece) {
        return switch (piece) {
            case PAWN -> PAWN_VAL;
            case KNIGHT -> KNIGHT_VAL;
            case BISHOP -> BISHOP_VAL;
            case ROOK -> ROOK_VAL;
            case QUEEN -> QUEEN_VAL;
            case KING -> 0;
        };
    }

    private static int[] getTable(PieceType piece) {
        return switch (piece) {
            case PAWN -> PAWN_TABLE;
            case KNIGHT -> KNIGHT_TABLE;
            case BISHOP -> BISHOP_TABLE;
            case KING -> KING_TABLE;
            default -> new int[64]; // Empty table for Rook/Queen
        };
    }
}