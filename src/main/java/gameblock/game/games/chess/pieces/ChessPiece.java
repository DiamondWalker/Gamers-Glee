package gameblock.game.games.chess.pieces;

import gameblock.game.games.chess.ChessGame;
import gameblock.game.games.chess.ChessTeam;
import gameblock.util.physics.Vec2i;

import java.util.ArrayList;
import java.util.List;

public abstract class ChessPiece {
    protected final ChessGame game;

    private int currX;
    private int currY;

    public final ChessTeam team;

    public final int textureU;
    public final int textureV;

    public ChessPiece(ChessGame game, ChessTeam team, int x, int y, int spriteSheetPos) {
        this.game = game;
        this.team = team;
        currX = x;
        currY = y;
        textureU = team == ChessTeam.BLACK ? ChessGame.SQUARE_SIZE : 0;
        textureV = spriteSheetPos * ChessGame.SQUARE_SIZE;
    }

    public int getX() {
        return currX;
    }

    public int getY() {
        return currY;
    }

    public void updatePosition(int x, int y) {
        currX = x;
        currY = y;
    }

    public boolean canMoveTo(int x, int y) {
        if (x < 0 || x >= 8) return false;
        if (y < 0 || y >= 8) return false;

        ChessPiece otherPiece = game.getPieceAt(x, y);
        if (otherPiece != null && otherPiece.team == team) return false;

        for (Vec2i move : getPossibleMoves()) {
            int newX = currX + move.getX();
            int newY = currY + (team == ChessTeam.BLACK ? -move.getY() : move.getY());

            if (newX == x && newY == y) return true;
        }

        return false;
    }

    protected final List<Vec2i> traceLine(int offX, int offY) {
        ArrayList<Vec2i> positions = new ArrayList<>();

        int x = 0;//currX;
        int y = 0;//currY;
        for (int i = 0; i < 8; i++) {
            x += offX;
            y += offY;

            positions.add(new Vec2i(x, y));
            if (game.getPieceAt(x + currX, y + currY) != null) break;
        }

        return positions;
    }

    abstract List<Vec2i> getPossibleMoves();
}
