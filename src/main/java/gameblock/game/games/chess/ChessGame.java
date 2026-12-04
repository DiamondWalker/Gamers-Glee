package gameblock.game.games.chess;

import gameblock.GameblockMod;
import gameblock.game.GameInstance;
import gameblock.game.games.chess.pieces.*;
import gameblock.registry.GameblockGames;
import gameblock.util.rendering.ColorF;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Stack;

public class ChessGame extends GameInstance<ChessNetworkManager> {
    public static ResourceLocation SPRITE = ResourceLocation.fromNamespaceAndPath(GameblockMod.MODID, "textures/gui/game/chess.png");
    public static final int SQUARE_SIZE = 14;

    private ArrayList<ChessPiece> pieces = new ArrayList<>();
    private Stack<ChessPiece> removedPieces = new Stack<>();

    private ChessPiece movingPiece = null;
    private int movingTicks = 0;
    private int movedFromX = 0;
    private int movedFromY = 0;

    private KingPiece whiteKing = null;
    private KingPiece blackKing = null;

    // client only
    private ChessPiece selectedPiece = null;

    public ChessGame(boolean clientSide) {
        super(clientSide, GameblockGames.CHESS.get());
    }

    @Override
    public void initialize() {
        super.initialize();

        for (int i = 0; i < 8; i++) {
            pieces.add(new PawnPiece(this, ChessTeam.WHITE, i, 1));
            pieces.add(new PawnPiece(this, ChessTeam.BLACK, i, 6));
        }

        pieces.add(new RookPiece(this, ChessTeam.WHITE, 0, 0));
        pieces.add(new RookPiece(this, ChessTeam.WHITE, 7, 0));
        pieces.add(new RookPiece(this, ChessTeam.BLACK, 0, 7));
        pieces.add(new RookPiece(this, ChessTeam.BLACK, 7, 7));

        pieces.add(new KnightPiece(this, ChessTeam.WHITE, 1, 0));
        pieces.add(new KnightPiece(this, ChessTeam.WHITE, 6, 0));
        pieces.add(new KnightPiece(this, ChessTeam.BLACK, 1, 7));
        pieces.add(new KnightPiece(this, ChessTeam.BLACK, 6, 7));

        pieces.add(new BishopPiece(this, ChessTeam.WHITE, 2, 0));
        pieces.add(new BishopPiece(this, ChessTeam.WHITE, 5, 0));
        pieces.add(new BishopPiece(this, ChessTeam.BLACK, 2, 7));
        pieces.add(new BishopPiece(this, ChessTeam.BLACK, 5, 7));

        pieces.add(new QueenPiece(this, ChessTeam.WHITE, 4, 0));
        pieces.add(new QueenPiece(this, ChessTeam.BLACK, 4, 7));

        pieces.add(whiteKing = new KingPiece(this, ChessTeam.WHITE, 3, 0));
        pieces.add(blackKing = new KingPiece(this, ChessTeam.BLACK, 3, 7));
    }

    public void movePieceTo(ChessPiece piece, int x, int y) {
        if (!piece.canMoveTo(x, y)) throw new IllegalStateException("Cannot move chess piece to (" + x + ", " + y + ")");

        ChessPiece pieceToKill = getPieceAt(x, y);
        if (pieceToKill != null) {
            pieces.remove(pieceToKill);
            removedPieces.add(pieceToKill);
        }

        movingPiece = piece;
        movingTicks = 0;
        movedFromX = piece.getX();
        movedFromY = piece.getY();

        piece.updatePosition(x, y);
    }

    public ChessPiece getPieceAt(int x, int y) {
        for (ChessPiece piece : pieces) {
            if (piece.getX() == x && piece.getY() == y) {
                return piece;
            }
        }

        return null;
    }

    @Override
    protected ChessNetworkManager getNetworkManager() {
        return new ChessNetworkManager(this);
    }

    @Override
    protected void tick() {
        if (movingPiece != null) {
            if (movingTicks++ >= 20) {
                movingPiece = null;
            }
        }

        if (getGameTime() % 60 == 0) {
            for (int i = 1; i < 8; i++) {
                ChessPiece piece = getPieceAt(1, i);
                if (piece != null && piece.canMoveTo(1, i + 1)) {
                    movePieceTo(piece, 1, i + 1);
                    break;
                }
            }
        }
    }

    @Override
    protected void render(float partialTicks) {
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                ColorF color = (x % 2 == y % 2) ? new ColorF(1.0f, 1.0f, 0.8f) : new ColorF(0.14F, 0.1F, 0.1F);

                float drawX = x * SQUARE_SIZE - (SQUARE_SIZE * 8 / 2) + SQUARE_SIZE / 2;
                float drawY = y * SQUARE_SIZE - (SQUARE_SIZE * 8 / 2) + SQUARE_SIZE / 2;

                renderer.drawRectangle(drawX, drawY, 14, 14, color, 0);
            }
        }

        for (ChessPiece piece : pieces) {
            float drawX = piece.getX() * SQUARE_SIZE - (SQUARE_SIZE * 8 / 2) + SQUARE_SIZE / 2;
            float drawY = piece.getY() * SQUARE_SIZE - (SQUARE_SIZE * 8 / 2) + SQUARE_SIZE / 2;
            float angle = 0.0f;

            if (piece == movingPiece) {
                float prevDrawX = movedFromX * SQUARE_SIZE - (SQUARE_SIZE * 8 / 2) + SQUARE_SIZE / 2;
                float prevDrawY = movedFromY * SQUARE_SIZE - (SQUARE_SIZE * 8 / 2) + SQUARE_SIZE / 2;

                float prog = Mth.clamp((partialTicks + movingTicks) / 20, 0.0f, 1.0f);
                drawX = Mth.lerp(prog, prevDrawX, drawX);
                drawY = Mth.lerp(prog, prevDrawY, drawY);

                if (!removedPieces.isEmpty()) {
                    ChessPiece removingPiece = removedPieces.peek();
                    renderer.drawTexture(
                            SPRITE,
                            removingPiece.getX() * SQUARE_SIZE - (SQUARE_SIZE * 8 / 2) + SQUARE_SIZE / 2,
                            removingPiece.getY() * SQUARE_SIZE - (SQUARE_SIZE * 8 / 2) + SQUARE_SIZE / 2,
                            SQUARE_SIZE,
                            SQUARE_SIZE,
                            angle,
                            removingPiece.textureU,
                            removingPiece.textureV,
                            SQUARE_SIZE,
                            SQUARE_SIZE,
                            new ColorF(1.0f, 1.0f, 1.0f, 1.0f - prog)
                    );
                }
            }

            renderer.drawTexture(
                    SPRITE,
                    drawX,
                    drawY,
                    SQUARE_SIZE,
                    SQUARE_SIZE,
                    angle,
                    piece.textureU,
                    piece.textureV,
                    SQUARE_SIZE,
                    SQUARE_SIZE
            );
        }
    }
}
