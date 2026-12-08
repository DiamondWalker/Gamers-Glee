package gameblock.game.games.chess;

import gameblock.game.games.chess.pieces.ChessPiece;

import java.util.List;

public interface IChessBoard {
    ChessPiece getPieceAt(int x, int y);

    List<ChessPiece> getAllPieces();
}
