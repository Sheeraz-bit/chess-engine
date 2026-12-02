package chess_backend.engine.board;

import chess_backend.engine.pieces.Color;
import chess_backend.engine.pieces.PieceType;

public class Board {

    private final long[][] bitboards = new long[2][6];

    private Color sideToMove = Color.WHITE;
    private int castlingRights = 15;
    private int enPassantSquare = -1;
    private int halfmoveClock = 0;
    private int fullmoveNumber = 1;

    public Board() {
        initializeStartingPosition();
    }

    private void initializeStartingPosition() {
        bitboards[0][0] = 0x000000000000FF00L;
        bitboards[0][1] = 0x0000000000000042L;
        bitboards[0][2] = 0x0000000000000024L;
        bitboards[0][3] = 0x0000000000000081L;
        bitboards[0][4] = 0x0000000000000008L;
        bitboards[0][5] = 0x0000000000000010L;

        bitboards[1][0] = 0x00FF000000000000L;
        bitboards[1][1] = 0x4200000000000000L;
        bitboards[1][2] = 0x2400000000000000L;
        bitboards[1][3] = 0x8100000000000000L;
        bitboards[1][4] = 0x0800000000000000L;
        bitboards[1][5] = 0x1000000000000000L;
    }

    public long getBitboard(Color color, PieceType piece) {
        return bitboards[color.ordinal()][piece.ordinal()];
    }

    public void clear() {
        for (int i = 0; i < 2; i++) {
            java.util.Arrays.fill(bitboards[i], 0L);
        }
    }

    public void setPiece(Color color, PieceType piece, int square) {
        bitboards[color.ordinal()][piece.ordinal()] |= (1L << square);
    }

    // ===== Phase A additions =====

    public void removePiece(Color color, PieceType piece, int square) {
        bitboards[color.ordinal()][piece.ordinal()] &= ~(1L << square);
    }

    public void removePieceAt(int square) {
        for (Color c : Color.values()) {
            for (PieceType p : PieceType.values()) {
                bitboards[c.ordinal()][p.ordinal()] &= ~(1L << square);
            }
        }
    }

    /**
     * Returns {Color, PieceType} at square, or null if empty.
     */
    public Object[] getPieceAt(int square) {
        long bit = 1L << square;
        for (Color c : Color.values()) {
            for (PieceType p : PieceType.values()) {
                if ((bitboards[c.ordinal()][p.ordinal()] & bit) != 0) {
                    return new Object[]{c, p};
                }
            }
        }
        return null;
    }

    public boolean isEmpty(int square) {
        return getPieceAt(square) == null;
    }

    /**
     * Moves a piece from -> to, removing any captured piece at `to`.
     */
    public void movePiece(int from, int to) {
        Object[] piece = getPieceAt(from);
        if (piece == null) {
            throw new IllegalStateException("No piece at square " + from);
        }
        Color color = (Color) piece[0];
        PieceType type = (PieceType) piece[1];

        removePieceAt(from);
        removePieceAt(to);
        setPiece(color, type, to);
    }

    public Board copy() {
        Board b = new Board();
        b.clear();
        for (int i = 0; i < 2; i++) {
            System.arraycopy(this.bitboards[i], 0, b.bitboards[i], 0, 6);
        }
        b.sideToMove = this.sideToMove;
        b.castlingRights = this.castlingRights;
        b.enPassantSquare = this.enPassantSquare;
        b.halfmoveClock = this.halfmoveClock;
        b.fullmoveNumber = this.fullmoveNumber;
        return b;
    }

    // ===== Existing getters/setters =====

    public Color getSideToMove() { return sideToMove; }
    public void setSideToMove(Color sideToMove) { this.sideToMove = sideToMove; }

    public int getCastlingRights() { return castlingRights; }
    public void setCastlingRights(int rights) { this.castlingRights = rights; }

    public int getEnPassantSquare() { return enPassantSquare; }
    public void setEnPassantSquare(int square) { this.enPassantSquare = square; }

    public int getHalfmoveClock() { return halfmoveClock; }
    public void setHalfmoveClock(int clock) { this.halfmoveClock = clock; }

    public int getFullmoveNumber() { return fullmoveNumber; }
    public void setFullmoveNumber(int number) { this.fullmoveNumber = number; }
}