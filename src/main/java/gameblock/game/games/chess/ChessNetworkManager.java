package gameblock.game.games.chess;

import gameblock.GameblockMod;
import gameblock.game.GameUpdate;
import gameblock.game.GameUpdateType;
import gameblock.game.NetworkManager;
import gameblock.game.games.chess.pieces.ChessPiece;

import java.util.UUID;

public class ChessNetworkManager extends NetworkManager<ChessGame> {
    private final GameUpdateType<ChessGame> playerTeamUpdate = registerMessage(this::receivePlayerTeamUpdate, false, true);
    private final GameUpdateType<ChessGame> moveSelection = registerMessage(this::receiveMoveSelection, true, false);
    private final GameUpdateType<ChessGame> advanceTurn = registerMessage(this::receiveAdvanceTurn, false, true);

    public ChessNetworkManager(ChessGame game) {
        super(game);
    }

    public void sendPlayerTeamUpdate(ChessTeam team, UUID sendTo) {
        playerTeamUpdate.sendToClient(sendTo).add(team);
    }

    public void receivePlayerTeamUpdate(GameUpdate.Incoming update, UUID sender) {
        game.myTeam = update.get(ChessTeam.class);
    }

    public void sendMoveSelection(ChessPiece movedPiece, int x, int y) {
        moveSelection.sendToServer()
                .add(movedPiece.getX())
                .add(movedPiece.getY())
                .add(x)
                .add(y);
    }

    public void receiveMoveSelection(GameUpdate.Incoming update, UUID sender) {
        int pieceX = update.get(Integer.class);
        int pieceY = update.get(Integer.class);
        int toX = update.get(Integer.class);
        int toY = update.get(Integer.class);

        if (game.teamToMove == game.getPlayerTeam(sender)) {
            ChessPiece piece = game.getPieceAt(pieceX, pieceY);
            if (piece != null) {
                if (piece.team == game.getPlayerTeam(sender)) {
                    if (piece.canMoveTo(toX, toY)) {
                        game.movePieceTo(piece, toX, toY);
                    } else {
                        GameblockMod.LOGGER.warn(
                                "Received invalid chess move: {} cannot move from ({}, {}) to ({}, {})",
                                piece.getClass().getName(),
                                pieceX,
                                pieceY,
                                toX,
                                toY
                        );
                    }
                } else {
                    GameblockMod.LOGGER.warn(
                            "Received invalid chess move: {} at ({}, {}) does not belong to this player",
                            piece.getClass().getName(),
                            pieceX,
                            pieceY
                    );
                }
            } else {
                GameblockMod.LOGGER.warn(
                        "Received invalid chess move: there is no piece at ({}, {})",
                        pieceX,
                        pieceY
                );
            }
        } else {
            GameblockMod.LOGGER.warn(
                    "Received invalid chess move: it is not this player's turn"
            );
        }
    }

    public void sendAdvanceTurn(ChessPiece movedPiece, int x, int y, ChessTeam teamToMove) {
        advanceTurn.sendToAllClients()
                .add(movedPiece.getX())
                .add(movedPiece.getY())
                .add(x)
                .add(y)
                .add(teamToMove);
    }

    public void receiveAdvanceTurn(GameUpdate.Incoming update, UUID sender) {
        int pieceX = update.get(Integer.class);
        int pieceY = update.get(Integer.class);
        int toX = update.get(Integer.class);
        int toY = update.get(Integer.class);
        ChessTeam teamToMove = update.get(ChessTeam.class);

        ChessPiece piece = game.getPieceAt(pieceX, pieceY);
        game.movePieceTo(piece, toX, toY);
        game.teamToMove = teamToMove;
    }
}
