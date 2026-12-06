package gameblock.game.games.chess.pieces;

import gameblock.game.games.chess.ChessGame;
import gameblock.game.games.chess.ChessTeam;
import gameblock.util.physics.Vec2i;

import java.util.ArrayList;

public class PawnPiece extends ChessPiece {
    public PawnPiece(ChessGame game, ChessTeam team, int x, int y) {
        super(game, team, x, y, 0);
    }

    @Override
    ArrayList<Vec2i> getPossibleMoves() {
        ArrayList<Vec2i> moves = new ArrayList<>();

        if (game.getPieceAt(getX(), getY() + 1) == null) {
            moves.add(new Vec2i(0, 1));

            if ((getY() == 1 || getY() == 6) && game.getPieceAt(getX(), getY() + 2) == null) { // starting lines
                moves.add(new Vec2i(0, 2));
            }
        }

        if (game.getPieceAt(getX() + 1, getY() + 1) != null && game.getPieceAt(getX() + 1, getY() + 1).team != team) {
            moves.add(new Vec2i(1, 1));
        }

        if (game.getPieceAt(getX() - 1, getY() + 1) != null && game.getPieceAt(getX() - 1, getY() + 1).team != team) {
            moves.add(new Vec2i(-1, 1));
        }

        return moves;
    }
}
