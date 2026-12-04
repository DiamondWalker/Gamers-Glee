package gameblock.game.games.os;

import gameblock.game.GamePrompt;
import gameblock.util.rendering.ColorF;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;

public class DisconnectedGamePrompt extends GamePrompt<GameblockOS> {
    public DisconnectedGamePrompt(GameblockOS game) {
        super(game);
    }

    @Override
    public boolean click(Vec2 clickCoordinates) {
        if (Math.abs(clickCoordinates.x) < 40 && Math.abs(clickCoordinates.y - -7) < 10) {
            close();
            return true;
        }
        return false;
    }

    @Override
    public void render(float partialTicks) {
        game.renderer.drawRectangle(0, 0, 130, 54, new ColorF(0.0f), 0);
        game.renderer.drawHollowRectangle(0, 0, 130, 54, 2, new ColorF(1.0f), 0);

        game.renderer.drawText(0, 15, 0.8f, new ColorF(1.0f), Component.translatable("gui.gameblock.os.disconnected"));

        Vec2 mouse = game.controls.getMouseCoordinates();
        ColorF buttonColor = Math.abs(mouse.x) < 40 && Math.abs(mouse.y - -7) < 10 ? new ColorF(1.0f, 1.0f, 0.0f) : new ColorF(1.0f);
        game.renderer.drawHollowRectangle(0, -7, 80, 20, 1, buttonColor, 0);
        game.renderer.drawText(0, -7, 0.8f, buttonColor, Component.translatable("gui.gameblock.os.disconnected_confirm"));
    }
}
