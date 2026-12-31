package box.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Locale;

public class BoxClient implements ClientModInitializer {
    public static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    public static int swingTicks = 0; // 0 = normal
    private static boolean hitSound = true;
    private static boolean hitboxes = false;

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, code, "MV Client"));
    }

    @Override
    public void onInitializeClient() {
        KeyBinding hitboxKey = key("Mostrar hitbox", GLFW.GLFW_KEY_H);
        KeyBinding musicKey = key("Tocar/parar música", GLFW.GLFW_KEY_J);
        KeyBinding swingKey = key("Mudar swing", GLFW.GLFW_KEY_K);
        KeyBinding soundKey = key("Hit sound", GLFW.GLFW_KEY_G);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            while (hitboxKey.wasPressed()) {
                hitboxes = !hitboxes;
                mc.getEntityRenderDispatcher().setRenderHitboxes(hitboxes);
            }
            while (musicKey.wasPressed()) {
                say(mc, Music.toggle(FabricLoader.getInstance().getConfigDir().resolve("mvclient")));
            }
            while (swingKey.wasPressed()) {
                swingTicks = swingTicks == 0 ? 10 : swingTicks == 10 ? 4 : 0;
                say(mc, "Swing: " + (swingTicks == 0 ? "normal" : swingTicks == 10 ? "lento" : "rápido"));
            }
            while (soundKey.wasPressed()) {
                hitSound = !hitSound;
                say(mc, "Hit sound: " + (hitSound ? "ligado" : "desligado"));
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && hitSound) player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6f, 1.6f);
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register((ctx, delta) -> hud(ctx));
        WorldRenderEvents.AFTER_ENTITIES.register(BoxClient::lyrics);
    }

    private static void say(MinecraftClient mc, String msg) {
        mc.player.sendMessage(Text.literal(msg), true);
    }

    private static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.options.debugEnabled) return;
        long limit = System.currentTimeMillis() - 1000;
        while (!CLICKS.isEmpty() && CLICKS.peek() < limit) CLICKS.poll();
        String[] lines = {
                "FPS: " + mc.getCurrentFps(),
                "CPS: " + CLICKS.size(),
                String.format(Locale.ROOT, "Saturação: %.1f", mc.player.getHungerManager().getSaturationLevel())
        };
        for (int i = 0; i < lines.length; i++) {
            ctx.drawTextWithShadow(mc.textRenderer, lines[i], 5, 5 + i * 11, 0xFFFFFF);
        }
    }

    /** Letra girando em volta do personagem (veja em terceira pessoa, F5) */
    private static void lyrics(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        String line = Music.currentLine();
        if (line.isEmpty() || mc.player == null || context.consumers() == null
                || mc.options.getPerspective().isFirstPerson()) return;

        float td = context.tickDelta();
        Vec3d cam = context.camera().getPos();
        double angle = (System.currentTimeMillis() % 8000) / 8000.0 * Math.PI * 2;
        double x = MathHelper.lerp(td, mc.player.prevX, mc.player.getX()) + Math.cos(angle) * 1.3;
        double y = MathHelper.lerp(td, mc.player.prevY, mc.player.getY()) + 1.4;
        double z = MathHelper.lerp(td, mc.player.prevZ, mc.player.getZ()) + Math.sin(angle) * 1.3;

        MatrixStack m = context.matrixStack();
        m.push();
        m.translate(x - cam.x, y - cam.y, z - cam.z);
        m.multiply(context.camera().getRotation());
        m.scale(-0.025f, -0.025f, 0.025f);
        TextRenderer font = mc.textRenderer;
        font.draw(line, -font.getWidth(line) / 2f, 0, 0xFFFF55FF, false,
                m.peek().getPositionMatrix(), context.consumers(),
                TextRenderer.TextLayerType.NORMAL, 0x40000000, 0xF000F0);
        m.pop();
    }
}
