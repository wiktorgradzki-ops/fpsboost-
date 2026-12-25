package pl.fpsboost;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.Random;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class FpsBoost implements ClientModInitializer {
    private final Random random = new Random();
    private boolean enabled = false;
    private int target = 2000;
    private int shown = 2000;
    private int ticks = 0;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
            literal("fps")
                .then(literal("boost")
                    .executes(ctx -> {
                        enable(2000);
                        ctx.getSource().sendFeedback(Text.literal("Licznik na pokaz: ok. 2000 fps"));
                        return 1;
                    })
                    .then(argument("ile", IntegerArgumentType.integer(1, 100000))
                        .executes(ctx -> {
                            int value = IntegerArgumentType.getInteger(ctx, "ile");
                            enable(value);
                            ctx.getSource().sendFeedback(Text.literal("Licznik na pokaz: ok. " + value + " fps"));
                            return 1;
                        })))
                .then(literal("off")
                    .executes(ctx -> {
                        enabled = false;
                        ctx.getSource().sendFeedback(Text.literal("Licznik wylaczony"));
                        return 1;
                    }))));

        // nowa liczba co 10 tickow (pol sekundy), w zakresie +/- 5%
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (enabled && ++ticks >= 10) {
                ticks = 0;
                roll();
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (enabled && !client.options.hudHidden) {
                context.drawTextWithShadow(client.textRenderer, shown + " fps", 5, 5, 0xFFFFFF);
            }
        });
    }

    private void enable(int value) {
        target = value;
        enabled = true;
        roll();
    }

    private void roll() {
        int spread = Math.max(1, target / 20);
        shown = Math.max(1, target - spread + random.nextInt(spread * 2 + 1));
    }
}
