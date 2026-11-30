package gameblock.item;

import gameblock.game.Game;
import gameblock.game.GameInstance;
import gameblock.registry.GameblockGames;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CartridgeItem<T extends GameInstance<?>> extends Item {
    private final RegistryObject<Game<T>> gameType;
    private final int minPlayers;
    private final int maxPlayers;

    public CartridgeItem(RegistryObject<Game<T>> game) {
        this(game, 1, 1);
    }

    public CartridgeItem(RegistryObject<Game<T>> game, int minPlayers, int maxPlayers) {
        super(new Item.Properties().stacksTo(1));
        this.gameType = game;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);

        if (minPlayers == maxPlayers) {
            pTooltipComponents.add(Component.translatable("item.gameblock.cartridge.players", minPlayers).withStyle(ChatFormatting.DARK_PURPLE));
        } else {
            pTooltipComponents.add(Component.translatable("item.gameblock.cartridge.players", minPlayers, maxPlayers).withStyle(ChatFormatting.DARK_PURPLE));
        }
    }

    public Game<T> getGame() {
        return gameType.get();
    }
}
