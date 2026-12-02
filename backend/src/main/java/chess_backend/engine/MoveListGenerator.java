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
                bb &= bb - 1; 

                long targets = MoveGenerator.generateMoves(board, from, color, piece);
                
                // En Passant generation
                if (piece == PieceType.PAWN && board.getEnPassantSquare() != -1) {
                    int epSq = board.getEnPassantSquare();
                    int epRank = epSq / 8;
                    int fromRank = from / 8;
                    
                    // White captures on rank 5 (index 4), Black captures on rank 4 (index 3)
                    boolean correctRank = (color == Color.WHITE && fromRank == 4) || 
                                          (color == Color.BLACK && fromRank == 3);
                    
                    if (correctRank && Math.abs((epSq % 8) - (from % 8)) == 1) {
                        targets |= (1L << epSq);
                    }
                }

                while (targets != 0) {
                    int to = Long.numberOfTrailingZeros(targets);
                    targets &= targets - 1;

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
        
        // Castling
        long kingBB = board.getBitboard(color, PieceType.KING);
        int kingSq = Long.numberOfTrailingZeros(kingBB);
        
        boolean onStartSquare = (color == Color.WHITE && kingSq == 4) || 
                                (color == Color.BLACK && kingSq == 60);

        if (onStartSquare) {
            long castlingTargets = MoveGenerator.generateCastlingMoves(board, color);
            while (castlingTargets != 0) {
                int to = Long.numberOfTrailingZeros(castlingTargets);
                castlingTargets &= castlingTargets - 1;
                moves.add(new Move(kingSq, to));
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