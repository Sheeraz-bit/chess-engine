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
            Board next = MoveExecutor.execute(board, move);
            if (!AttackDetector.isInCheck(next, mover)) {
                legal.add(move);
            }
        }
        return legal;
    }
}