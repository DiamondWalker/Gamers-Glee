package gameblock.game.games.chess.pieces;

import gameblock.game.games.chess.ChessGame;
import gameblock.game.games.chess.ChessTeam;
import gameblock.util.physics.Vec2i;

import java.util.ArrayList;
import java.util.List;

public class QueenPiece extends ChessPiece {
    public QueenPiece(ChessGame game, ChessTeam team, int x, int y) {
        super(game, team, x, y, 4);
    }

    @Override
    List<Vec2i> getPossibleMoves() {
        ArrayList<Vec2i> moves = new ArrayList<>();

        moves.addAll(traceLine(0, 1));
        moves.addAll(traceLine(0, -1));
        moves.addAll(traceLine(1, 0));
        moves.addAll(traceLine(-1, 0));
        moves.addAll(traceLine(1, 1));
        moves.addAll(traceLine(-1, 1));
        moves.addAll(traceLine(1, -1));
        moves.addAll(traceLine(-1, -1));

        return moves;
    }
}
