package gameblock.game.games.chess.ai;

import gameblock.game.games.chess.IChessBoard;
import gameblock.game.games.chess.pieces.ChessPiece;

import java.util.List;

public class ChessBoardView implements IChessBoard {
    private final ChessPiece[] pieces;

    private ChessBoardView(ChessPiece[] pieces) {
        this.pieces = pieces;
    }

    public ChessBoardView(IChessBoard board) {
        List<ChessPiece> boardPieces = board.getAllPieces();
        pieces = new ChessPiece[boardPieces.size()];

        for (int i = 0; i < pieces.length; i++) {
            ChessPiece oldPiece = boardPieces.get(i);
            pieces[i] = new ChessPiece(this, oldPiece.type, oldPiece.team, oldPiece.getX(), oldPiece.getY());
        }
    }

    public ChessBoardView moveTo(int fromX, int fromY, int toX, int toY) {
        ChessPiece movingPiece = getPieceAt(fromX, fromY);
        ChessPiece pieceToRemove = getPieceAt(toX, toY);

        int index = 0;
        ChessPiece[] newPieces = new ChessPiece[pieceToRemove != null ? pieces.length - 1 : pieces.length];
        ChessBoardView newView = new ChessBoardView(newPieces);
        for (ChessPiece piece : pieces) {
            if (piece == pieceToRemove) continue;

            if (piece == movingPiece) {
                newPieces[index++] = new ChessPiece(newView, piece.type, piece.team, toX, toY);
            } else {
                newPieces[index++] = new ChessPiece(newView, piece.type, piece.team, piece.getX(), piece.getY());
            }
        }

        return newView;
    }

    @Override
    public List<ChessPiece> getAllPieces() {
        return List.of(pieces);
    }

    @Override
    public ChessPiece getPieceAt(int x, int y) {
        for (ChessPiece piece : pieces) {
            if (piece.getX() == x && piece.getY() == y) {
                return piece;
            }
        }

        return null;
    }
}
