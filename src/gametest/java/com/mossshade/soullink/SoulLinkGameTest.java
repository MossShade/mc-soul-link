package com.mossshade.soullink;

import com.mossshade.soullink.config.ConfigManager;
import com.mossshade.soullink.utility.TestPlayerFactory;
import net.fabricmc.fabric.api.gametest.v1.CustomTestMethodInvoker;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.NonNull;

import java.lang.reflect.Method;

public class SoulLinkGameTest implements CustomTestMethodInvoker {

    @Override
    public void invokeTestMethod(@NonNull GameTestHelper context, Method method) throws ReflectiveOperationException {
        method.invoke(this, context);
    }

    @GameTest
    public void damagePropagates(GameTestHelper context) {
        ServerLevel level = context.getLevel();

        ConfigManager.CONFIG.enabled = true;

        ServerPlayer playerOne = TestPlayerFactory.create(level, "PlayerOneDamage").player();
        ServerPlayer playerTwo = TestPlayerFactory.create(level, "PlayerOneDamage").player();

        float initialHealthOne = playerOne.getHealth();
        float initialHealthTwo = playerTwo.getHealth();

        context.hurt(playerOne, level.damageSources().generic(), 5.0F);

        context.assertTrue(
                playerOne.getHealth() < initialHealthOne,
                "Player one should have taken damage"
        );

        context.runAfterDelay(1, () -> {
            context.assertTrue(
                    playerTwo.getHealth() < initialHealthTwo,
                    "Player two should have received shared damage"
            );

            context.assertValueEqual(
                    playerTwo.getHealth(),
                    playerOne.getHealth(),
                    "Players should have the same health"
            );

            level.getServer().getPlayerList().remove(playerOne);
            level.getServer().getPlayerList().remove(playerTwo);

            context.succeed();
        });
    }

    @GameTest
    public void healthPoolForPlayersJoiningLate(GameTestHelper context) {
        ServerLevel level = context.getLevel();

        ConfigManager.CONFIG.enabled = true;

        ServerPlayer playerOne = TestPlayerFactory.create(level, "PlayerOneHealth").player();

        float initialHealthOne = playerOne.getHealth();

        context.hurt(playerOne, level.damageSources().generic(), 5.0F);

        context.assertTrue(
                playerOne.getHealth() < initialHealthOne,
                "Player one should have taken damage"
        );

        ServerPlayer playerTwo = TestPlayerFactory.create(level, "PlayerTwoHealth").player();

        context.runAfterDelay(1, () -> {
            context.assertValueEqual(
                    playerTwo.getHealth(),
                    playerOne.getHealth(),
                    "Players should have the same health"
            );

            level.getServer().getPlayerList().remove(playerOne);
            level.getServer().getPlayerList().remove(playerTwo);

            context.succeed();
        });
    }

}
