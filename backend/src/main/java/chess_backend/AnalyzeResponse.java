package chess_backend;

import java.util.List;

public class AnalyzeResponse {
    private int evaluation;
    private List<MoveDto> bestMoves;

    public AnalyzeResponse(int evaluation, List<MoveDto> bestMoves) {
        this.evaluation = evaluation;
        this.bestMoves = bestMoves;
    }

    public int getEvaluation() { return evaluation; }
    public List<MoveDto> getBestMoves() { return bestMoves; }

    public static class MoveDto {
        private String move; // UCI format, e.g., "e2e4"
        private int score;

        public MoveDto(String move, int score) {
            this.move = move;
            this.score = score;
        }

        public String getMove() { return move; }
        public int getScore() { return score; }
    }
}