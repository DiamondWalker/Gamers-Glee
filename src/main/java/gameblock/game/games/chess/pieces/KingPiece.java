package gameblock.game.games.chess.pieces;

import gameblock.game.games.chess.ChessGame;
import gameblock.game.games.chess.ChessTeam;
import gameblock.util.physics.Vec2i;

import java.util.List;

public class KingPiece extends ChessPiece {
    public KingPiece(ChessGame game, ChessTeam team, int x, int y) {
        super(game, team, x, y, 5);
    }

    @Override
    List<Vec2i> getPossibleMoves() {
        return List.of(
                new Vec2i(0, 1),
                new Vec2i(0, -1),
                new Vec2i(1, 0),
                new Vec2i(-1, 0),
                new Vec2i(1, 1),
                new Vec2i(-1, 1),
                new Vec2i(1, -1),
                new Vec2i(-1, -1)
        );
    }
}
