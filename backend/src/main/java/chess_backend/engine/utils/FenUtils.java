
package chess_backend.engine.utils;

import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;
import chess_backend.engine.pieces.PieceType;

public class FenUtils {

    public static Board fromFen(String fen) {
        String[] parts = fen.split(" ");

        if (parts.length != 6) {
            throw new IllegalArgumentException("Invalid FEN");
        }

        Board board = new Board();
        board.clear();

        String[] ranks = parts[0].split("/");

        if (ranks.length != 8) {
            throw new IllegalArgumentException("Invalid board position");
        }

        for (int rank = 0; rank < 8; rank++) {
            int file = 0;

            for (char c : ranks[rank].toCharArray()) {
                if (Character.isDigit(c)) {
                    file += Character.getNumericValue(c);
                } else {
                    Color color = Character.isUpperCase(c)
                            ? Color.WHITE : Color.BLACK;

                    PieceType piece = getPieceType(c);
                    int square = (7 - rank) * 8 + file;

                    if (file >= 8 || piece == null) {
                        throw new IllegalArgumentException("Invalid FEN piece");
                    }

                    board.setPiece(color, piece, square);
                    file++;
                }
            }

            if (file != 8) {
                throw new IllegalArgumentException("Invalid FEN rank");
            }
        }

        board.setSideToMove(parts[1].equals("w")
                ? Color.WHITE : Color.BLACK);

        int rights = 0;
        if (parts[2].contains("K")) rights |= 1;
        if (parts[2].contains("Q")) rights |= 2;
        if (parts[2].contains("k")) rights |= 4;
        if (parts[2].contains("q")) rights |= 8;

        board.setCastlingRights(rights);
        board.setEnPassantSquare(
                parts[3].equals("-") ? -1 : squareFromString(parts[3])
        );
        board.setHalfmoveClock(Integer.parseInt(parts[4]));
        board.setFullmoveNumber(Integer.parseInt(parts[5]));

        return board;
    }

    public static String toFen(Board board) {
        StringBuilder fen = new StringBuilder();

        for (int rank = 7; rank >= 0; rank--) {
            int empty = 0;

            for (int file = 0; file < 8; file++) {
                int square = rank * 8 + file;
                char pieceChar = getPieceAt(board, square);

                if (pieceChar == '\0') {
                    empty++;
                } else {
                    if (empty > 0) {
                        fen.append(empty);
                        empty = 0;
                    }
                    fen.append(pieceChar);
                }
            }

            if (empty > 0) fen.append(empty);
            if (rank > 0) fen.append('/');
        }

        fen.append(board.getSideToMove() == Color.WHITE ? " w " : " b ");

        int rights = board.getCastlingRights();

        String castling = "";
        if ((rights & 1) != 0) castling += "K";
        if ((rights & 2) != 0) castling += "Q";
        if ((rights & 4) != 0) castling += "k";
        if ((rights & 8) != 0) castling += "q";

        fen.append(castling.isEmpty() ? "-" : castling);

        int ep = board.getEnPassantSquare();
        fen.append(" ").append(ep == -1 ? "-" : squareToString(ep));

        fen.append(" ").append(board.getHalfmoveClock());
        fen.append(" ").append(board.getFullmoveNumber());

        return fen.toString();
    }

    private static PieceType getPieceType(char c) {
        return switch (Character.toLowerCase(c)) {
            case 'p' -> PieceType.PAWN;
            case 'n' -> PieceType.KNIGHT;
            case 'b' -> PieceType.BISHOP;
            case 'r' -> PieceType.ROOK;
            case 'q' -> PieceType.QUEEN;
            case 'k' -> PieceType.KING;
            default -> null;
        };
    }

    private static char getPieceAt(Board board, int square) {
        for (Color color : Color.values()) {
            for (PieceType piece : PieceType.values()) {
                if ((board.getBitboard(color, piece) & (1L << square)) != 0) {
                    char c = switch (piece) {
                        case PAWN -> 'p';
                        case KNIGHT -> 'n';
                        case BISHOP -> 'b';
                        case ROOK -> 'r';
                        case QUEEN -> 'q';
                        case KING -> 'k';
                    };

                    return color == Color.WHITE
                            ? Character.toUpperCase(c) : c;
                }
            }
        }
        return '\0';
    }

    private static int squareFromString(String square) {
        int file = square.charAt(0) - 'a';
        int rank = square.charAt(1) - '1';
        return rank * 8 + file;
    }

    private static String squareToString(int square) {
        return "" + (char) ('a' + square % 8)
                + (char) ('1' + square / 8);
    }
}
