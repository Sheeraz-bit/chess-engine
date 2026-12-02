package chess_backend.engine;

import java.util.ArrayList;
import java.util.List;

import chess_backend.engine.board.Board;
import chess_backend.engine.pieces.Color;

public class LegalMoveGenerator {

    public static List<Move> generateLegalMoves(Board board) {
        Color mover = board.getSideToMove();
        List<Move> legal = new ArrayList<>();

        for (Move move : MoveListGenerator.generatePseudoLegalMoves(board)) {
            int from = move.getFrom();
            int to = move.getTo();
            
            Object[] piece = board.getPieceAt(from);
            boolean isCastle = (piece != null && piece[1] == chess_backend.engine.pieces.PieceType.KING) && (Math.abs(to - from) == 2);

            // 1. Can't castle out of check
            if (isCastle && AttackDetector.isInCheck(board, mover)) {
                continue;
            }

            // 2. Can't castle through check
            if (isCastle) {
                int midSquare = (from + to) / 2;
                if (AttackDetector.isSquareAttacked(board, midSquare, mover == Color.WHITE ? Color.BLACK : Color.WHITE)) {
                    continue;
                }
            }

            // 3. Execute move and verify king is not in check
            Board next = MoveExecutor.execute(board, move);
            if (!AttackDetector.isInCheck(next, mover)) {
                legal.add(move);
            }
        }
        return legal;
    }
}