package ru.heroforms.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import ru.heroforms.Form;
import ru.heroforms.Net;

public class HeroScreen extends Screen {
    private static final int W = 92, H = 130, GAP = 8;
    public HeroScreen() { super(Component.literal("Выбор персонажа")); }

    private int left() { return (width - (W * 3 + GAP * 2)) / 2; }
    private int top() { return (height - H) / 2; }
    private boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fillGradient(0, 0, width, height, 0xC0100820, 0xD0061830);
        g.drawCenteredString(font, "✦ ВЫБЕРИ ПЕРСОНАЖА ✦", width / 2, top() - 22, 0xFFFFE08A);
        for (int i = 0; i < 3; i++) {
            Form f = Form.values()[i + 1];
            int x = left() + i * (W + GAP);
            boolean hover = in(mx, my, x, top(), W, H);
            int y = top() - (hover ? 4 : 0);
            g.fill(x - 2, y - 2, x + W + 2, y + H + 2, hover ? 0xFFFFFFFF : f.color);
            g.fillGradient(x, y, x + W, y + H, 0xFF1B1B2E, (f.color & 0x00FFFFFF) | 0x66000000);
            preview(g, ClientState.texture(f.name().toLowerCase(java.util.Locale.ROOT)), x + W / 2 - 24, y + 10);
            g.drawCenteredString(font, f.title, x + W / 2, y + H - 18, f.color);
            if (hover) g.drawCenteredString(font, f.info, width / 2, top() + H + 10, 0xFFFFFFFF);
        }
        int bx = width / 2 - 50, by = top() + H + 26;
        g.fill(bx, by, bx + 100, by + 18, in(mx, my, bx, by, 100, 18) ? 0xFF666688 : 0xFF333348);
        g.drawCenteredString(font, "Обычный вид", width / 2, by + 5, 0xFFFFFFFF);
    }

    /** фигурка спереди из частей скина, масштаб x3 */
    private void preview(GuiGraphics g, Identifier t, int x, int y) {
        part(g, t, x + 12, y, 8, 8, 8, 8);
        part(g, t, x + 12, y + 24, 20, 20, 8, 12);
        part(g, t, x, y + 24, 44, 20, 4, 12);
        part(g, t, x + 36, y + 24, 36, 52, 4, 12);
        part(g, t, x + 12, y + 60, 4, 20, 4, 12);
        part(g, t, x + 24, y + 60, 20, 52, 4, 12);
    }
    private void part(GuiGraphics g, Identifier t, int x, int y, int u, int v, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, t, x, y, u, v, w * 3, h * 3, w, h, 64, 64);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < 3; i++)
            if (in(event.x(), event.y(), left() + i * (W + GAP), top(), W, H)) return choose(i + 1);
        if (in(event.x(), event.y(), width / 2 - 50, top() + H + 26, 100, 18)) return choose(0);
        return super.mouseClicked(event, doubleClick);
    }
    private boolean choose(int id) {
        ClientPlayNetworking.send(new Net.Action(id));
        onClose();
        return true;
    }
    @Override
    public boolean isPauseScreen() { return false; }
}
