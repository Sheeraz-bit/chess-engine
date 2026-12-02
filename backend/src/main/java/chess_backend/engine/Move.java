
package chess_backend.engine;

import chess_backend.engine.pieces.PieceType;

public class Move {

    private final int from;
    private final int to;
    private final PieceType promotion;

    public Move(int from, int to) {
        this(from, to, null);
    }

    public Move(int from, int to, PieceType promotion) {
        if (from < 0 || from >= 64 || to < 0 || to >= 64 || from == to) {
            throw new IllegalArgumentException("Invalid move squares");
        }

        this.from = from;
        this.to = to;
        this.promotion = promotion;
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }

    public PieceType getPromotion() {
        return promotion;
    }
}
