package chess_backend;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import chess_backend.engine.Search;
import chess_backend.engine.board.Board;
import chess_backend.engine.utils.FenUtils;

@RestController
@RequestMapping("/api/engine")
@CrossOrigin(origins = "http://localhost:5173") // Allow React to connect
public class EngineController {

    @PostMapping("/analyze")
    public AnalyzeResponse analyze(@RequestBody AnalyzeRequest request) {
        // 1. Load board from FEN
        Board board = FenUtils.fromFen(request.getFen());

        // 2. Search for top 3 moves
        List<Search.SearchResult> topMoves = Search.findTopMoves(
                board, request.getDepth(), 3);

        // 3. Convert to DTO
        List<AnalyzeResponse.MoveDto> moveDtos = topMoves.stream()
            .map(r -> new AnalyzeResponse.MoveDto(
                    squareToUci(r.move().getFrom()) + squareToUci(r.move().getTo()),
                    r.score()
            ))
            .collect(Collectors.toList());

        int overallEval = topMoves.isEmpty() ? 0 : topMoves.get(0).score();

        return new AnalyzeResponse(overallEval, moveDtos);
    }

    private String squareToUci(int square) {
        return "" + (char) ('a' + (square % 8)) + (char) ('1' + (square / 8));
    }
}