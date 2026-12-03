import { useState } from 'react';
import { Chessboard } from 'react-chessboard';
import { Chess } from 'chess.js';
import { analyzePosition } from './services/api';

const START_FEN = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1';

function App() {
  const [game, setGame] = useState(new Chess());
  const [fen, setFen] = useState(START_FEN);
  const [history, setHistory] = useState([]);
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(false);

  const updateAnalysis = async (currentFen) => {
    setLoading(true);
    try {
      const data = await analyzePosition(currentFen, 3);
      setAnalysis(data);
    } catch (error) {
      console.error("Engine Error:", error);
    }
    setLoading(false);
  };

  const onDrop = (sourceSquare, targetSquare) => {
    // 1. Create a copy of the game
    const gameCopy = new Chess(game.fen());
    
    try {
      // 2. Try to make the move
      const move = gameCopy.move({
        from: sourceSquare,
        to: targetSquare,
        promotion: 'q', 
      });

      // 3. If move is invalid (chess.js returned null), reject it
      if (!move) {
        console.log("Invalid move");
        return false;
      }

      // 4. If valid, update state synchronously
      setGame(gameCopy);
      const newFen = gameCopy.fen();
      setFen(newFen);
      setHistory(gameCopy.history());
      
      // 5. Call API
      updateAnalysis(newFen);
      
      // 6. Return true to allow the drop
      return true; 
    } catch (error) {
      // chess.js v1.0+ throws an error on invalid moves
      console.log("Move threw error:", error.message);
      return false;
    }
  };

  const evalBarHeight = analysis 
    ? Math.max(0, Math.min(100, 50 + (analysis.evaluation / 10))) 
    : 50;

  return (
    <div className="min-h-screen bg-gray-900 text-white font-sans">
      <header className="bg-gray-800 p-4 flex justify-between items-center shadow-md">
        <h1 className="text-xl font-bold tracking-wider text-emerald-400">Chess Analysis Studio</h1>
        <div className="space-x-4">
          <button className="px-4 py-2 bg-gray-700 hover:bg-gray-600 rounded text-sm font-semibold transition">Import FEN</button>
          <button className="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 rounded text-sm font-semibold transition">Export PGN</button>
        </div>
      </header>

      <main className="max-w-6xl mx-auto p-6 grid grid-cols-1 md:grid-cols-3 gap-8 mt-4">
        <div className="md:col-span-2 flex flex-col items-center">
          <div className="w-full max-w-[600px] flex gap-4">
            
            <div className="w-6 h-[600px] bg-gray-700 rounded-full overflow-hidden flex flex-col justify-end relative shadow-inner">
              <div 
                className="w-full bg-white transition-all duration-500 ease-out"
                style={{ height: `${evalBarHeight}%` }}
              ></div>
            </div>

            <div className="flex-grow">
              <Chessboard 
                position={fen} 
                onPieceDrop={onDrop}
                boardWidth={560}
                customDarkSquareStyle={{ backgroundColor: '#4b5563' }}
                customLightSquareStyle={{ backgroundColor: '#9ca3af' }}
              />
            </div>
          </div>
        </div>

        <div className="flex flex-col space-y-6">
          <div className="bg-gray-800 p-5 rounded-lg shadow-lg border border-gray-700">
            <h2 className="text-lg font-semibold mb-4 text-emerald-400 flex items-center justify-between">
              Engine Analysis
              {loading && <span className="text-xs text-gray-400 font-normal animate-pulse">Calculating...</span>}
            </h2>
            
            {analysis ? (
              <div className="space-y-3">
                <div className="flex justify-between items-center pb-2 border-b border-gray-700">
                  <span className="text-gray-400 text-sm">Evaluation</span>
                  <span className={`font-mono font-bold ${analysis.evaluation > 0 ? 'text-white' : 'text-gray-400'}`}>
                    {(analysis.evaluation / 100).toFixed(2)}
                  </span>
                </div>
                
                {analysis.bestMoves.map((best, idx) => (
                  <div key={idx} className="flex justify-between items-center bg-gray-900/50 p-2 rounded">
                    <span className="font-mono text-emerald-300">{best.move}</span>
                    <span className="font-mono text-gray-400 text-sm">{(best.score / 100).toFixed(2)}</span>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-gray-500 text-sm">Make a move to analyze.</p>
            )}
          </div>

          <div className="bg-gray-800 p-5 rounded-lg shadow-lg border border-gray-700 flex-grow">
            <h2 className="text-lg font-semibold mb-4 text-emerald-400">Move History</h2>
            <div className="max-h-64 overflow-y-auto pr-2 space-y-2">
              {history.length === 0 ? (
                <p className="text-gray-500 text-sm">No moves yet.</p>
              ) : (
                history.reduce((result, move, index) => {
                  if (index % 2 === 0) {
                    result.push(
                      <div key={index} className="flex text-sm">
                        <span className="w-8 text-gray-500">{Math.floor(index / 2) + 1}.</span>
                        <span className="w-16 font-mono text-white">{move}</span>
                      </div>
                    );
                  } else {
                    result[result.length - 1] = (
                      <div key={index} className="flex text-sm">
                        {result[result.length - 1].props.children}
                        <span className="w-16 font-mono text-gray-400">{move}</span>
                      </div>
                    );
                  }
                  return result;
                }, [])
              )}
            </div>
          </div>

        </div>
      </main>
    </div>
  );
}

export default App;