package chess_backend.engine;

import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;
import chess_backend.engine.pieces.PieceType;

public class AttackDetector {

    /**
     * True if `square` is attacked by any piece of `byColor`.
     * Uses the existing MoveGenerator — simple and correct,
     * though it generates all moves for all pieces of byColor.
     */
    public static boolean isSquareAttacked(Board board, int square, Color byColor) {
        for (PieceType piece : PieceType.values()) {
            long bb = board.getBitboard(byColor, piece);
            while (bb != 0) {
                int from = Long.numberOfTrailingZeros(bb);
                bb &= bb - 1;

                long attacks = MoveGenerator.generateMoves(board, from, byColor, piece);

                // Pawns only attack diagonally — strip forward moves
                if (piece == PieceType.PAWN) {
                    attacks = pawnAttacksOnly(from, byColor, attacks);
                }

                if ((attacks & (1L << square)) != 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * MoveGenerator for pawns includes forward pushes; for attack detection
     * we only want diagonal captures. A forward push lands on the same file
     * as the source, so remove any target on that file.
     */
    private static long pawnAttacksOnly(int from, Color byColor, long attacks) {
        int file = from % 8;
        long sameFile = 0L;
        for (int rank = 0; rank < 8; rank++) {
            sameFile |= 1L << (rank * 8 + file);
        }
        return attacks & ~sameFile;
    }

    /**
     * Finds the king square for `color`. Assumes exactly one king.
     */
    public static int findKing(Board board, Color color) {
        long king = board.getBitboard(color, PieceType.KING);
        if (king == 0) {
            throw new IllegalStateException("No " + color + " king on board");
        }
        return Long.numberOfTrailingZeros(king);
    }

    /**
     * True if `color`'s king is currently in check.
     */
    public static boolean isInCheck(Board board, Color color) {
        int kingSquare = findKing(board, color);
        Color opponent = (color == Color.WHITE) ? Color.BLACK : Color.WHITE;
        return isSquareAttacked(board, kingSquare, opponent);
    }
}