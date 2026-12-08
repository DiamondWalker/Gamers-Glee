package gameblock.game.games.chess;

import com.google.common.collect.ImmutableList;
import gameblock.GameblockMod;
import gameblock.game.GameInstance;
import gameblock.game.games.chess.ai.ChessAI;
import gameblock.game.games.chess.pieces.*;
import gameblock.registry.GameblockGames;
import gameblock.util.physics.Direction1D;
import gameblock.util.rendering.ColorF;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.UUID;

public class ChessGame extends GameInstance<ChessNetworkManager> implements IChessBoard {
    public static ResourceLocation SPRITE = ResourceLocation.fromNamespaceAndPath(GameblockMod.MODID, "textures/gui/game/chess.png");
    public static final int SQUARE_SIZE = 16;

    private ArrayList<ChessPiece> pieces = new ArrayList<>();
    private Stack<ChessPiece> removedPieces = new Stack<>();

    private ChessPiece whiteKing = null;
    private ChessPiece blackKing = null;

    ChessTeam teamToMove = ChessTeam.WHITE;
    private UUID whitePlayer;
    private UUID blackPlayer;

    private ChessAI ai = new ChessAI(ChessTeam.BLACK);

    // client only
    private ChessPiece selectedPiece;


    private ChessPiece removingPiece = null;
    private ChessPiece movingPiece = null;
    private int movingTicks = 0;
    private int movedFromX = 0;
    private int movedFromY = 0;

    ChessTeam myTeam;

    public ChessGame(boolean clientSide) {
        super(clientSide, GameblockGames.CHESS.get());
    }

    @Override
    public void initialize() {
        super.initialize();

        for (int i = 0; i < 8; i++) {
            pieces.add(new ChessPiece(this, ChessPieceType.PAWN, ChessTeam.WHITE, i, 1));
            pieces.add(new ChessPiece(this, ChessPieceType.PAWN, ChessTeam.BLACK, i, 6));
        }

        pieces.add(new ChessPiece(this, ChessPieceType.ROOK, ChessTeam.WHITE, 0, 0));
        pieces.add(new ChessPiece(this, ChessPieceType.ROOK, ChessTeam.WHITE, 7, 0));
        pieces.add(new ChessPiece(this, ChessPieceType.ROOK, ChessTeam.BLACK, 0, 7));
        pieces.add(new ChessPiece(this, ChessPieceType.ROOK, ChessTeam.BLACK, 7, 7));

        pieces.add(new ChessPiece(this, ChessPieceType.KNIGHT, ChessTeam.WHITE, 1, 0));
        pieces.add(new ChessPiece(this, ChessPieceType.KNIGHT, ChessTeam.WHITE, 6, 0));
        pieces.add(new ChessPiece(this, ChessPieceType.KNIGHT, ChessTeam.BLACK, 1, 7));
        pieces.add(new ChessPiece(this, ChessPieceType.KNIGHT, ChessTeam.BLACK, 6, 7));

        pieces.add(new ChessPiece(this, ChessPieceType.BISHOP, ChessTeam.WHITE, 2, 0));
        pieces.add(new ChessPiece(this, ChessPieceType.BISHOP, ChessTeam.WHITE, 5, 0));
        pieces.add(new ChessPiece(this, ChessPieceType.BISHOP, ChessTeam.BLACK, 2, 7));
        pieces.add(new ChessPiece(this, ChessPieceType.BISHOP, ChessTeam.BLACK, 5, 7));

        pieces.add(new ChessPiece(this, ChessPieceType.QUEEN, ChessTeam.WHITE, 4, 0));
        pieces.add(new ChessPiece(this, ChessPieceType.QUEEN, ChessTeam.BLACK, 4, 7));

        pieces.add(whiteKing = new ChessPiece(this, ChessPieceType.KING, ChessTeam.WHITE, 3, 0));
        pieces.add(blackKing = new ChessPiece(this, ChessPieceType.KING, ChessTeam.BLACK, 3, 7));

        // PLACEHOLDER
        if (!isClientSide()) {
            whitePlayer = players.getHostPlayer().getUUID();
        } else {
            myTeam = ChessTeam.WHITE;
        }
    }

    public void movePieceTo(ChessPiece piece, int x, int y) {
        if (!piece.canMoveTo(x, y)) throw new IllegalStateException("Cannot move chess piece to (" + x + ", " + y + ")");

        ChessPiece pieceToKill = getPieceAt(x, y);
        if (pieceToKill != null) {
            pieces.remove(pieceToKill);
            removedPieces.add(pieceToKill);
        }

        if (!isClientSide()) {
            teamToMove = teamToMove == ChessTeam.WHITE ? ChessTeam.BLACK : ChessTeam.WHITE;
            networkManager.sendAdvanceTurn(piece, x, y, teamToMove);
        } else {
            movingPiece = piece;
            movingTicks = 0;
            movedFromX = piece.getX();
            movedFromY = piece.getY();
            removingPiece = pieceToKill;
        }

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

    public List<ChessPiece> getAllPieces() {
        return ImmutableList.copyOf(pieces);
    }

    public ChessTeam getPlayerTeam(UUID player) {
        if (player.equals(whitePlayer)) return ChessTeam.WHITE;
        if (player.equals(blackPlayer)) return ChessTeam.BLACK;

        throw new IllegalArgumentException("This player doesn't have a team!");
    }

    public boolean amIReadyToMove() {
        if (!isClientSide()) throw new IllegalStateException("amIReadyToMove should not be called on the server side!");

        return myTeam == teamToMove && movingPiece == null;
    }

    @Override
    protected ChessNetworkManager getNetworkManager() {
        return new ChessNetworkManager(this);
    }

    @Override
    public void click(Vec2 clickCoordinates, Direction1D buttonPressed) {
        if (buttonPressed == Direction1D.LEFT && amIReadyToMove()) {
            int x = getTileCoord(clickCoordinates.x);
            int y = getTileCoord(clickCoordinates.y);

            if (x >= 0 && x < 8 && y >= 0 && y < 8) {
                if (selectedPiece != null && selectedPiece.canMoveTo(x, y)) {
                    networkManager.sendMoveSelection(selectedPiece, x, y);
                    selectedPiece = null;
                } else {
                    ChessPiece clickedOnPiece = getPieceAt(x, y);
                    if (clickedOnPiece != null && clickedOnPiece.team != myTeam) clickedOnPiece = null;
                    selectedPiece = clickedOnPiece;
                }
            }
        }
    }

    @Override
    protected void tick() {
        if (movingPiece != null) {
            if (movingTicks++ >= 60) {
                movingPiece = null;
                removingPiece = null;
            }
        }

        if (!isClientSide()) {
            if (teamToMove == ChessTeam.BLACK) {
                ai.pickMove(this, 5);
            }
        }
    }

    @Override
    protected void render(float partialTicks) {
        int mouseX = getTileCoord(controls.getMouseCoordinates().x);
        int mouseY = getTileCoord(controls.getMouseCoordinates().y);

        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                ColorF color = (x % 2 == y % 2) ? new ColorF(1.0f, 1.0f, 0.8f) : new ColorF(0.14F, 0.1F, 0.1F);

                if (amIReadyToMove()) {
                    if (selectedPiece != null) {
                        if (selectedPiece.getX() == x && selectedPiece.getY() == y) {
                            color = color.fadeTo(ColorF.CYAN, 0.3f);
                        } else if (selectedPiece.canMoveTo(x, y)) {
                            if (getPieceAt(x, y) != null && getPieceAt(x, y).team != selectedPiece.team) {
                                color = color.fadeTo(ColorF.RED, 0.3f);
                            } else {
                                color = color.fadeTo(ColorF.YELLOW, 0.3f);
                            }
                        }
                    }

                    if (x == mouseX && y == mouseY) {
                        color = color.fadeTo(ColorF.WHITE, 0.3f);
                    }
                }

                float drawX = x * SQUARE_SIZE - (SQUARE_SIZE * 8 / 2) + SQUARE_SIZE / 2;
                float drawY = y * SQUARE_SIZE - (SQUARE_SIZE * 8 / 2) + SQUARE_SIZE / 2;

                renderer.drawRectangle(drawX, drawY, SQUARE_SIZE, SQUARE_SIZE, color, 0);
            }
        }

        for (ChessPiece piece : pieces) {
            if (piece == movingPiece) continue;

            renderer.drawTexture(
                    SPRITE,
                    getDrawCoord(piece.getX()),
                    getDrawCoord(piece.getY()),
                    SQUARE_SIZE,
                    SQUARE_SIZE,
                    0.0f,
                    piece.textureU,
                    piece.textureV,
                    SQUARE_SIZE,
                    SQUARE_SIZE
            );
        }

        if (movingPiece != null) {
            float f = Mth.clamp((partialTicks + movingTicks) / 60, 0.0f, 1.0f);
            float ease = -20 * f * f * f * f * f * f * f // -20 * f^7
                    + 70 * f * f * f * f * f * f // 70 * f^6
                    - 84 * f * f * f * f * f // -84 * f^5
                    + 35 * f * f * f * f; // 35 * f^4
            float easeDerivative = -140 * f * f * f * f * f * f
                    + 420 * f * f * f * f * f
                    - 420 * f * f * f * f
                    + 140 * f * f * f;

            if (removingPiece != null) {
                renderer.drawTexture(
                        SPRITE,
                        getDrawCoord(removingPiece.getX()),
                        getDrawCoord(removingPiece.getY()),
                        SQUARE_SIZE,
                        SQUARE_SIZE,
                        0.0f,
                        removingPiece.textureU,
                        removingPiece.textureV,
                        SQUARE_SIZE,
                        SQUARE_SIZE,
                        new ColorF(1.0f, 1.0f, 1.0f, 1.0f - f)
                );
            }

            renderer.drawTexture(
                    SPRITE,
                    Mth.lerp(ease, getDrawCoord(movedFromX), getDrawCoord(movingPiece.getX())),
                    Mth.lerp(ease, getDrawCoord(movedFromY), getDrawCoord(movingPiece.getY())),
                    SQUARE_SIZE,
                    SQUARE_SIZE,
                    -easeDerivative * (getDrawCoord(movingPiece.getX()) - getDrawCoord(movedFromX)) / 250,
                    movingPiece.textureU,
                    movingPiece.textureV,
                    SQUARE_SIZE,
                    SQUARE_SIZE
            );
        }
    }

    private float getDrawCoord(int tileCoord) {
        return tileCoord * SQUARE_SIZE - (SQUARE_SIZE * 8 / 2) + SQUARE_SIZE / 2;
    }

    private int getTileCoord(float drawCoord) {
        return (int)Math.floor((drawCoord + (SQUARE_SIZE * 8 / 2)) / SQUARE_SIZE);
    }
}
