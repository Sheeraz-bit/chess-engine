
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

        // Remove castling moves from normal king moves
        int rights = board.getCastlingRights();
        if (color == Color.WHITE && square == 4) {
            if ((rights & 1) != 0) moves &= ~(1L << 6); // Remove g1
            if ((rights & 2) != 0) moves &= ~(1L << 2); // Remove c1
        } else if (color == Color.BLACK && square == 60) {
            if ((rights & 4) != 0) moves &= ~(1L << 62); // Remove g8
            if ((rights & 8) != 0) moves &= ~(1L << 58); // Remove c8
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
    // CASTLING
    public static long generateCastlingMoves(Board board, Color color) {
        int rights = board.getCastlingRights();
        long moves = 0L;
        
        long allPieces = getAllPieces(board);
        long empty = ~allPieces;
        int rank = color == Color.WHITE ? 0 : 7;

        // King-side (O-O)
        boolean kingSideRight = color == Color.WHITE ? (rights & 1) != 0 : (rights & 4) != 0;
        if (kingSideRight) {
            int fSq = rank * 8 + 5;
            int gSq = rank * 8 + 6;
            int rookSq = rank * 8 + 7;
            
            // Squares between king and rook must be empty
            if (((empty & (1L << fSq)) != 0) && ((empty & (1L << gSq)) != 0)) {
                // Rook MUST exist
                if (board.getPieceAt(rookSq) != null) {
                    moves |= 1L << gSq;
                }
            }
        }

        // Queen-side (O-O-O)
        boolean queenSideRight = color == Color.WHITE ? (rights & 2) != 0 : (rights & 8) != 0;
        if (queenSideRight) {
            int bSq = rank * 8 + 1;
            int cSq = rank * 8 + 2;
            int dSq = rank * 8 + 3;
            int rookSq = rank * 8 + 0;
            
            if (((empty & (1L << bSq)) != 0) && 
                ((empty & (1L << cSq)) != 0) && 
                ((empty & (1L << dSq)) != 0)) {
                // Rook MUST exist
                if (board.getPieceAt(rookSq) != null) {
                    moves |= 1L << cSq;
                }
            }
        }
        return moves;
    }
}
