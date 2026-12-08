package gameblock.game.games.chess.pieces;

public enum ChessPieceType {
    PAWN(10),
    ROOK(50),
    KNIGHT(30),
    BISHOP(30),
    QUEEN(90),
    KING(900);

    public final int value;

    ChessPieceType(int value) {
        this.value = value;
    }
}
