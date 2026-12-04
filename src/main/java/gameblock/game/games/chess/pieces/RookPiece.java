package gameblock.game.games.chess.pieces;

import gameblock.game.games.chess.ChessGame;
import gameblock.game.games.chess.ChessTeam;
import gameblock.util.physics.Vec2i;

import java.util.ArrayList;
import java.util.List;

public class RookPiece extends ChessPiece {
    public RookPiece(ChessGame game, ChessTeam team, int x, int y) {
        super(game, team, x, y, 1);
    }

    @Override
    List<Vec2i> getPossibleMoves() {
        ArrayList<Vec2i> moves = new ArrayList<>();

        for (int i = 0; i < 8; i++) {
            moves.add(new Vec2i(i, 0));
            moves.add(new Vec2i(-i, 0));
            moves.add(new Vec2i(0, i));
            moves.add(new Vec2i(0, -i));
        }

        return moves;
    }
}
