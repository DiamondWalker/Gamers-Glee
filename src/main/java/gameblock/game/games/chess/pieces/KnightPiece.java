package gameblock.game.games.chess.pieces;

import gameblock.game.games.chess.ChessGame;
import gameblock.game.games.chess.ChessTeam;
import gameblock.util.physics.Vec2i;

import java.util.List;

public class KnightPiece extends ChessPiece {
    public KnightPiece(ChessGame game, ChessTeam team, int x, int y) {
        super(game, team, x, y, 2);
    }

    @Override
    List<Vec2i> getPossibleMoves() {
        return List.of(
                new Vec2i(2, 1),
                new Vec2i(2, -1),
                new Vec2i(-2, 1),
                new Vec2i(-2, -1),

                new Vec2i(1, 2),
                new Vec2i(1, -2),
                new Vec2i(-1, 2),
                new Vec2i(-1, -2)
        );
    }
}
