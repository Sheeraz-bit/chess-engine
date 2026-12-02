package chess_backend.engine;

import java.util.ArrayList;
import java.util.List;

import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;
import chess_backend.engine.pieces.PieceType;

public class MoveListGenerator {

    /**
     * All pseudo-legal moves for the side to move.
     * No check filtering yet — that happens in LegalMoveGenerator.
     */
    public static List<Move> generatePseudoLegalMoves(Board board) {
        Color color = board.getSideToMove();
        List<Move> moves = new ArrayList<>();

        for (PieceType piece : PieceType.values()) {
            long bb = board.getBitboard(color, piece);
            while (bb != 0) {
                int from = Long.numberOfTrailingZeros(bb);
                bb &= bb - 1; // clear lowest bit

                long targets = MoveGenerator.generateMoves(board, from, color, piece);
                while (targets != 0) {
                    int to = Long.numberOfTrailingZeros(targets);
                    targets &= targets - 1;

                    // Pawn promotion: emit 4 variants (Q, R, B, N)
                    if (piece == PieceType.PAWN && isPromotionRank(color, to)) {
                        for (PieceType promo : new PieceType[]{
                                PieceType.QUEEN, PieceType.ROOK,
                                PieceType.BISHOP, PieceType.KNIGHT}) {
                            moves.add(new Move(from, to, promo));
                        }
                    } else {
                        moves.add(new Move(from, to));
                    }
                }
            }
        }
        return moves;
    }

    private static boolean isPromotionRank(Color color, int square) {
        int rank = square / 8;
        return (color == Color.WHITE && rank == 7)
            || (color == Color.BLACK && rank == 0);
    }
}