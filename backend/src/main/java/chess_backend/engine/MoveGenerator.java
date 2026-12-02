
package chess_backend.engine;

import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;
import chess_backend.engine.pieces.PieceType;

public class MoveGenerator {

    private static final int[][] KNIGHT_OFFSETS = {
        {1, 2}, {2, 1}, {2, -1}, {1, -2},
        {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}
    };

    private static final int[][] KING_OFFSETS = {
        {1, 1}, {1, 0}, {1, -1}, {0, 1},
        {0, -1}, {-1, 1}, {-1, 0}, {-1, -1}
    };

    private static final int[][] BISHOP_DIRECTIONS = {
        {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    private static final int[][] ROOK_DIRECTIONS = {
        {1, 0}, {-1, 0}, {0, 1}, {0, -1}
    };

    private static void validateSquare(int square) {
        if (square < 0 || square >= 64) {
            throw new IllegalArgumentException("Invalid square");
        }
    }

    private static long getPieces(Board board, Color color) {
        long pieces = 0L;

        for (PieceType piece : PieceType.values()) {
            pieces |= board.getBitboard(color, piece);
        }

        return pieces;
    }

    private static long getAllPieces(Board board) {
        return getPieces(board, Color.WHITE)
                | getPieces(board, Color.BLACK);
    }

    // KNIGHT
    public static long generateKnightMoves(
            Board board, int square, Color color) {

        validateSquare(square);

        int file = square % 8;
        int rank = square / 8;

        long ownPieces = getPieces(board, color);
        long moves = 0L;

        for (int[] offset : KNIGHT_OFFSETS) {
            int f = file + offset[0];
            int r = rank + offset[1];

            if (f >= 0 && f < 8 && r >= 0 && r < 8) {
                int target = r * 8 + f;
                long bit = 1L << target;

                if ((ownPieces & bit) == 0) {
                    moves |= bit;
                }
            }
        }

        return moves;
    }

    // BISHOP AND ROOK
    public static long generateSlidingMoves(
            Board board, int square, Color color, int[][] directions) {

        validateSquare(square);

        long ownPieces = getPieces(board, color);
        long allPieces = getAllPieces(board);

        int file = square % 8;
        int rank = square / 8;

        long moves = 0L;

        for (int[] direction : directions) {
            int f = file + direction[0];
            int r = rank + direction[1];

            while (f >= 0 && f < 8 && r >= 0 && r < 8) {
                int target = r * 8 + f;
                long bit = 1L << target;

                if ((ownPieces & bit) != 0) {
                    break;
                }

                moves |= bit;

                if ((allPieces & bit) != 0) {
                    break;
                }

                f += direction[0];
                r += direction[1];
            }
        }

        return moves;
    }

    public static long generateBishopMoves(
            Board board, int square, Color color) {
        return generateSlidingMoves(
                board, square, color, BISHOP_DIRECTIONS);
    }

    public static long generateRookMoves(
            Board board, int square, Color color) {
        return generateSlidingMoves(
                board, square, color, ROOK_DIRECTIONS);
    }

    public static long generateQueenMoves(
            Board board, int square, Color color) {
        return generateBishopMoves(board, square, color)
                | generateRookMoves(board, square, color);
    }

    // PAWN
    public static long generatePawnMoves(
            Board board, int square, Color color) {

        validateSquare(square);

        int file = square % 8;
        int rank = square / 8;

        int direction = color == Color.WHITE ? 1 : -1;
        int startRank = color == Color.WHITE ? 1 : 6;

        long allPieces = getAllPieces(board);
        long enemyPieces = getPieces(
                board, color == Color.WHITE ? Color.BLACK : Color.WHITE);

        long moves = 0L;

        int nextRank = rank + direction;

        if (nextRank >= 0 && nextRank < 8) {
            int forwardSquare = nextRank * 8 + file;

            if ((allPieces & (1L << forwardSquare)) == 0) {
                moves |= 1L << forwardSquare;

                if (rank == startRank) {
                    int doubleSquare = (rank + 2 * direction) * 8 + file;

                    if ((allPieces & (1L << doubleSquare)) == 0) {
                        moves |= 1L << doubleSquare;
                    }
                }
            }

            // Diagonal captures
            for (int fileOffset : new int[]{-1, 1}) {
                int targetFile = file + fileOffset;

                if (targetFile >= 0 && targetFile < 8) {
                    int target = nextRank * 8 + targetFile;
                    long bit = 1L << target;

                    if ((enemyPieces & bit) != 0) {
                        moves |= bit;
                    }
                }
            }
        }

        return moves;
    }

    // KING
    public static long generateKingMoves(
            Board board, int square, Color color) {

        validateSquare(square);

        int file = square % 8;
        int rank = square / 8;

        long ownPieces = getPieces(board, color);
        long moves = 0L;

        for (int[] offset : KING_OFFSETS) {
            int f = file + offset[0];
            int r = rank + offset[1];

            if (f >= 0 && f < 8 && r >= 0 && r < 8) {
                int target = r * 8 + f;
                long bit = 1L << target;

                if ((ownPieces & bit) == 0) {
                    moves |= bit;
                }
            }
        }

        return moves;
    }

    // ALL MOVES FOR A PIECE
    public static long generateMoves(
            Board board, int square, Color color, PieceType piece) {

        return switch (piece) {
            case PAWN -> generatePawnMoves(board, square, color);
            case KNIGHT -> generateKnightMoves(board, square, color);
            case BISHOP -> generateBishopMoves(board, square, color);
            case ROOK -> generateRookMoves(board, square, color);
            case QUEEN -> generateQueenMoves(board, square, color);
            case KING -> generateKingMoves(board, square, color);
        };
    }
}
