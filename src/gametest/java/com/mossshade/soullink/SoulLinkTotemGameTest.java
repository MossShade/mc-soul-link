package com.mossshade.soullink;

import com.mossshade.soullink.config.ConfigManager;
import com.mossshade.soullink.utility.TestPlayerFactory;
import net.fabricmc.fabric.api.gametest.v1.CustomTestMethodInvoker;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

import java.lang.reflect.Method;

public class SoulLinkTotemGameTest implements CustomTestMethodInvoker {

    @Override
    public void invokeTestMethod(@NonNull GameTestHelper context, Method method) throws ReflectiveOperationException {
        method.invoke(this, context);
    }

    @GameTest
    public void saveAllPlayersWithTotemMainHand(GameTestHelper context) {
        ServerLevel level = context.getLevel();

        ConfigManager.CONFIG.enabled = true;

        ServerPlayer playerOne = TestPlayerFactory.create(level, "PlayerOneTotem").player();
        ServerPlayer playerTwo = TestPlayerFactory.create(level, "PlayerTwoTotem").player();

        playerOne.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        playerTwo.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));

        context.hurt(playerOne, level.damageSources().generic(), 20.0F);

        context.runAfterDelay(1, () -> {
            context.assertFalse(
                    playerOne.isDeadOrDying(),
                    "Player one should be saved"
            );

            context.assertValueEqual(
                    playerOne.getMainHandItem().getItem(),
                    ItemStack.EMPTY.getItem(),
                    "Player one totem should be consumed"
            );

            context.assertFalse(
                    playerTwo.isDeadOrDying(),
                    "Player two should be saved too"
            );

            context.assertValueEqual(
                    playerTwo.getOffhandItem().getItem(),
                    Items.TOTEM_OF_UNDYING,
                    "Player two totem should be kept"
            );

            level.getServer().getPlayerList().remove(playerOne);
            level.getServer().getPlayerList().remove(playerTwo);

            context.succeed();
        });
    }

    @GameTest
    public void saveAllPlayersWithTotemOffHand(GameTestHelper context) {
        ServerLevel level = context.getLevel();

        ConfigManager.CONFIG.enabled = true;

        ServerPlayer playerOne = TestPlayerFactory.create(level, "PlayerOneTotem").player();
        ServerPlayer playerTwo = TestPlayerFactory.create(level, "PlayerTwoTotem").player();

        playerOne.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));

        context.hurt(playerOne, level.damageSources().generic(), 20.0F);

        context.runAfterDelay(1, () -> {
            context.assertFalse(
                    playerOne.isDeadOrDying(),
                    "Player one should be saved"
            );

            context.assertFalse(
                    playerTwo.isDeadOrDying(),
                    "Player two should be saved too"
            );

            level.getServer().getPlayerList().remove(playerOne);
            level.getServer().getPlayerList().remove(playerTwo);

            context.succeed();
        });
    }

}
