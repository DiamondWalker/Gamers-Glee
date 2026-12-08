package gameblock.game.games.chess.pieces;

import gameblock.game.games.chess.ChessGame;
import gameblock.game.games.chess.ChessTeam;
import gameblock.game.games.chess.IChessBoard;
import gameblock.util.physics.Vec2i;

import java.util.ArrayList;
import java.util.List;

public final class ChessPiece {
    private final IChessBoard board;

    private int currX;
    private int currY;

    public final ChessPieceType type;
    public final ChessTeam team;

    public final int textureU;
    public final int textureV;

    public ChessPiece(IChessBoard board, ChessPieceType type, ChessTeam team, int x, int y) {
        this.board = board;
        this.type = type;
        this.team = team;
        currX = x;
        currY = y;
        textureU = team == ChessTeam.BLACK ? ChessGame.SQUARE_SIZE : 0;
        textureV = type.ordinal() * ChessGame.SQUARE_SIZE;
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

        ChessPiece otherPiece = board.getPieceAt(x, y);
        if (otherPiece != null && otherPiece.team == team) return false;

        for (Vec2i move : getPossibleMoves()) {
            int newX = currX + move.getX();
            int newY = currY + (team == ChessTeam.BLACK ? -move.getY() : move.getY());

            if (newX == x && newY == y) return true;
        }

        return false;
    }

    private List<Vec2i> traceLine(int offX, int offY) {
        ArrayList<Vec2i> positions = new ArrayList<>();

        int x = 0;//currX;
        int y = 0;//currY;
        for (int i = 0; i < 8; i++) {
            x += offX;
            y += offY;

            positions.add(new Vec2i(x, y));
            if (board.getPieceAt(x + currX, y + currY) != null) break;
        }

        return positions;
    }

    public List<Vec2i> getPossibleMoves() {
        switch (type) {
            case PAWN -> {
                ArrayList<Vec2i> moves = new ArrayList<>();

                if (board.getPieceAt(getX(), getY() + 1) == null) {
                    moves.add(new Vec2i(0, 1));

                    if ((getY() == 1 || getY() == 6) && board.getPieceAt(getX(), getY() + 2) == null) { // starting lines
                        moves.add(new Vec2i(0, 2));
                    }
                }

                if (board.getPieceAt(getX() + 1, getY() + 1) != null && board.getPieceAt(getX() + 1, getY() + 1).team != team) {
                    moves.add(new Vec2i(1, 1));
                }

                if (board.getPieceAt(getX() - 1, getY() + 1) != null && board.getPieceAt(getX() - 1, getY() + 1).team != team) {
                    moves.add(new Vec2i(-1, 1));
                }

                return moves;
            }
            case ROOK -> {
                ArrayList<Vec2i> moves = new ArrayList<>();

                moves.addAll(traceLine(0, 1));
                moves.addAll(traceLine(0, -1));
                moves.addAll(traceLine(1, 0));
                moves.addAll(traceLine(-1, 0));

                return moves;
            }
            case KNIGHT -> {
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
            case BISHOP -> {
                ArrayList<Vec2i> moves = new ArrayList<>();

                moves.addAll(traceLine(1, 1));
                moves.addAll(traceLine(-1, 1));
                moves.addAll(traceLine(1, -1));
                moves.addAll(traceLine(-1, -1));

                return moves;
            }
            case QUEEN -> {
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
            case KING -> {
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

        return List.of();
    }
}
