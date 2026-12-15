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

public class SoulLinkDeathGameTest implements CustomTestMethodInvoker {

    @Override
    public void invokeTestMethod(@NonNull GameTestHelper context, Method method) throws ReflectiveOperationException {
        method.invoke(this, context);
    }

    @GameTest(setupTicks = 10)
    public void noneTotemPlayerDeathShouldBeLethal(GameTestHelper context) {
        ServerLevel level = context.getLevel();

        ConfigManager.CONFIG.enabled = true;

        ServerPlayer playerOne = TestPlayerFactory.create(level, "PlayerOneDeath").player();
        ServerPlayer playerTwo = TestPlayerFactory.create(level, "PlayerTwoDeath").player();

        playerTwo.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        playerTwo.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));

        context.hurt(playerOne, level.damageSources().generic(), 20.0F);

        context.runAfterDelay(1, () -> {
            context.assertTrue(
                    playerOne.isDeadOrDying(),
                    "Player one should die"
            );

            context.assertTrue(
                    playerTwo.isDeadOrDying(),
                    "Player two should have died too"
            );

            level.getServer().getPlayerList().remove(playerOne);
            level.getServer().getPlayerList().remove(playerTwo);

            context.succeed();
        });
    }

}
