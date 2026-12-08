package gameblock.game.games.chess.ai;

import gameblock.game.games.chess.ChessGame;
import gameblock.game.games.chess.ChessTeam;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Random;

public class ChessAI {
    private final ChessTeam team;

    public ChessAI(ChessTeam team) {
        this.team = team;
    }

    public void pickMove(ChessGame game, int depth) {
        LinkedList<ChessAIMove> moves = new LinkedList<>();
        moves.addLast(new ChessAIMove(new ChessBoardView(game)));

        ChessTeam oppositeTeam = team == ChessTeam.WHITE ? ChessTeam.BLACK : ChessTeam.WHITE;
        while (moves.peekFirst().layer < depth) {
            ChessAIMove curr = moves.removeFirst();
            curr.evaluatePossibleMoves(
                    curr.layer % 2 == 0 ? team : oppositeTeam,
                    moves
            );
        }

        int currentMaxValue = 0;
        for (ChessAIMove move : moves) {
            currentMaxValue = Math.max(currentMaxValue, move.calculateScore(team));
        }

        ArrayList<ChessAIMove> maxValueMoves = new ArrayList<>();
        for (ChessAIMove move : moves) {
            if (move.calculateScore(team) == currentMaxValue) maxValueMoves.add(move);
        }

        ChessAIMove chosenMove = maxValueMoves.get(new Random().nextInt(maxValueMoves.size()));
        while (chosenMove.layer != 1) {
            chosenMove = chosenMove.previousMove;
        }

        game.movePieceTo(game.getPieceAt(chosenMove.fromX, chosenMove.fromY), chosenMove.toX, chosenMove.toY);
    }
}
