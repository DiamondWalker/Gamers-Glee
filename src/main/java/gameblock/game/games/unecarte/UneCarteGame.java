package gameblock.game.games.unecarte;

import gameblock.game.Game;
import gameblock.game.GameInstance;
import gameblock.registry.GameblockGames;

public class UneCarteGame extends GameInstance<UneCarteNetworkManager> {
    public UneCarteGame(boolean clientSide) {
        super(clientSide, GameblockGames.UNE_CARTE.get());
    }

    @Override
    protected UneCarteNetworkManager getNetworkManager() {
        return null;
    }

    @Override
    protected void tick() {

    }

    @Override
    protected void render(float partialTicks) {

    }
}
