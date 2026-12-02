package chess_backend.engine;

import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;
import chess_backend.engine.pieces.PieceType;

/**
 * Executes a Move on a Board. Updates side to move, halfmove clock,
 * fullmove number, and (later) castling rights / en passant square.
 */
public class MoveExecutor {

    public static Board execute(Board board, Move move) {
        Board next = board.copy();
        apply(next, move);
        return next;
    }

    /**
     * Applies move in place on `board`. Mutates and returns the same board.
     */
    public static Board apply(Board board, Move move) {
        int from = move.getFrom();
        int to = move.getTo();

        Object[] movingPiece = board.getPieceAt(from);
        if (movingPiece == null) {
            throw new IllegalStateException("No piece at square " + from);
        }

        Color color = (Color) movingPiece[0];
        PieceType type = (PieceType) movingPiece[1];

        if (color != board.getSideToMove()) {
            throw new IllegalStateException("Not " + color + "'s turn");
        }

        boolean isCapture = !board.isEmpty(to);
        boolean isPawnMove = (type == PieceType.PAWN);

        // === SPECIAL: En passant capture ===
        if (isPawnMove && to == board.getEnPassantSquare()) {
            // Captured pawn sits on same rank as `to`, but on `from`'s file
            int capturedPawnSquare = (from / 8) * 8 + (to % 8);
            board.removePieceAt(capturedPawnSquare);
            isCapture = true;
        }

        // === SPECIAL: Castling (king moves 2 squares) ===
        if (type == PieceType.KING && Math.abs(to - from) == 2) {
            int rank = from / 8;
            int rookFrom, rookTo;
            if (to > from) { // king-side
                rookFrom = rank * 8 + 7; // h-file
                rookTo   = rank * 8 + 5; // f-file
            } else {          // queen-side
                rookFrom = rank * 8 + 0; // a-file
                rookTo   = rank * 8 + 3; // d-file
            }
            // Move rook first, then king
            Object[] rook = board.getPieceAt(rookFrom);
            if (rook != null && rook[1] == PieceType.ROOK) {
                board.movePiece(rookFrom, rookTo);
            }
        }

        // === Execute move (captures handled inside movePiece) ===
        board.movePiece(from, to);

        // === SPECIAL: Promotion ===
        if (isPawnMove && move.getPromotion() != null) {
            // remove promoted pawn, add new piece
            board.removePiece(color, PieceType.PAWN, to);
            board.setPiece(color, move.getPromotion(), to);
        }

        // === Update clocks ===
        if (isPawnMove || isCapture) {
            board.setHalfmoveClock(0);
        } else {
            board.setHalfmoveClock(board.getHalfmoveClock() + 1);
        }

        if (color == Color.BLACK) {
            board.setFullmoveNumber(board.getFullmoveNumber() + 1);
        }

        // === Update en passant square (for next move) ===
        board.setEnPassantSquare(-1);
        if (isPawnMove) {
            int fromRank = from / 8;
            int toRank = to / 8;
            if (Math.abs(toRank - fromRank) == 2) {
                int epRank = (fromRank + toRank) / 2;
                board.setEnPassantSquare(epRank * 8 + (from % 8));
            }
        }

        // === Update castling rights (king/rook moves) ===
        int rights = board.getCastlingRights();
        if (type == PieceType.KING) {
            rights &= color == Color.WHITE ? ~0b0011 : ~0b1100;
        }
        if (type == PieceType.ROOK) {
            if (from == 0)  rights &= ~0b0010; // white Q
            if (from == 7)  rights &= ~0b0001; // white K
            if (from == 56) rights &= ~0b1000; // black q
            if (from == 63) rights &= ~0b0100; // black k
        }
        // If a rook got captured on its home square
        if (to == 0)  rights &= ~0b0010;
        if (to == 7)  rights &= ~0b0001;
        if (to == 56) rights &= ~0b1000;
        if (to == 63) rights &= ~0b0100;
        board.setCastlingRights(rights);

        // === Flip side to move ===
        board.setSideToMove(color == Color.WHITE ? Color.BLACK : Color.WHITE);

        return board;
    }
}