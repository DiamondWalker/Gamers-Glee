package gameblock.game.games.chess.ai;

import gameblock.game.games.chess.ChessTeam;
import gameblock.game.games.chess.pieces.ChessPiece;
import gameblock.util.physics.Vec2i;

import java.util.ArrayList;
import java.util.List;

public class ChessAIMove {
    public final ChessAIMove previousMove;

    public final int fromX;
    public final int fromY;
    public final int toX;
    public final int toY;
    public final int layer;

    private final ChessBoardView currentView;

    public ChessAIMove(ChessBoardView view) {
        this.previousMove = null;
        this.currentView = view;
        this.fromX = this.fromY = this.toX = this.toY = -1;
        this.layer = 0;
    }

    public ChessAIMove(ChessAIMove previousMove, ChessBoardView view, int fromX, int fromY, int toX, int toY) {
        this.previousMove = previousMove;
        this.currentView = view;
        this.fromX = fromX;
        this.fromY = fromY;
        this.toX = toX;
        this.toY = toY;
        this.layer = previousMove.layer + 1;
    }

    public void evaluatePossibleMoves(ChessTeam team, List<ChessAIMove> possibleMoves) {
        int currentScore = calculateScore(team);
        for (ChessPiece piece : currentView.getAllPieces()) {
            if (piece.team == team) {
                for (Vec2i possibleMove : piece.getPossibleMoves()) {
                    int newX = possibleMove.getX() + piece.getX();
                    int newY = possibleMove.getY() + piece.getY();
                    if (piece.canMoveTo(newX, newY)) {
                        ChessBoardView newView = currentView.moveTo(piece.getX(), piece.getY(), newX, newY);
                        ChessAIMove nextMove = new ChessAIMove(this, newView, piece.getX(), piece.getY(), newX, newY);
                        if (nextMove.calculateScore(team) >= currentScore) {
                            possibleMoves.add(nextMove);
                        }
                    }
                }
            }
        }
    }

    public int calculateScore(ChessTeam team) {
        int score = 0;

        for (ChessPiece piece : currentView.getAllPieces()) {
            if (piece.team == team) {
                score += piece.type.value;
            } else {
                score -= piece.type.value;
            }
        }

        return score;
    }
}
