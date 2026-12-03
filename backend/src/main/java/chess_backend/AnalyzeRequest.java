package chess_backend;

public class AnalyzeRequest {
    private String fen;
    private int depth = 3;

    public String getFen() { return fen; }
    public void setFen(String fen) { this.fen = fen; }
    public int getDepth() { return depth; }
    public void setDepth(int depth) { this.depth = depth; }
}