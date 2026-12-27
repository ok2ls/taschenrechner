package de.rechner;

import java.awt.Color;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Freie Farbwahl ueber Farbton, Saettigung und Helligkeit (16 Millionen Farben). */
public class EinstellungsMenue extends Screen {
    private static final int BREITE = 200;
    private final Screen zurueck;
    private final float[] hsb = new float[3];
    private int ziel = 0;

    public EinstellungsMenue(Screen zurueck) {
        super(Component.literal("Farben"));
        this.zurueck = zurueck;
        waehle(0);
    }

    private void waehle(int z) {
        ziel = z;
        int f = Einstellungen.farben[z];
        Color.RGBtoHSB(f >> 16 & 255, f >> 8 & 255, f & 255, hsb);
    }

    private int x0() { return width / 2 - BREITE / 2; }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal(Einstellungen.NAMEN[ziel] + "  >"), b -> {
            waehle((ziel + 1) % Einstellungen.NAMEN.length);
            b.setMessage(Component.literal(Einstellungen.NAMEN[ziel] + "  >"));
        }).bounds(x0(), 30, BREITE, 20).build());
        addRenderableWidget(Button.builder(modus(), b -> {
            Einstellungen.erweitert = !Einstellungen.erweitert;
            b.setMessage(modus());
        }).bounds(x0(), 140, BREITE, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Standardfarben"), b -> {
            Einstellungen.zuruecksetzen();
            waehle(ziel);
        }).bounds(x0(), 164, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(x0() + 102, 164, 98, 20).build());
    }

    private static Component modus() {
        return Component.literal("Modus: " + (Einstellungen.erweitert ? "Erweitert" : "Einfach"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.centeredText(font, title, width / 2, 14, 0xFFFFFFFF);
        for (int r = 0; r < 3; r++) {
            int y = 58 + r * 22;
            for (int i = 0; i < BREITE; i++) {
                float[] c = hsb.clone();
                c[r] = i / (float) (BREITE - 1);
                g.fill(x0() + i, y, x0() + i + 1, y + 16, Color.HSBtoRGB(c[0], c[1], c[2]));
            }
            int m = x0() + (int) (hsb[r] * (BREITE - 1));
            g.outline(m - 2, y - 2, 5, 20, 0xFFFFFFFF);
        }
        g.fill(x0(), 124, x0() + BREITE, 134, 0xFF000000 | Einstellungen.farben[ziel]);
    }

    private boolean regler(MouseButtonEvent e) {
        int r = (int) Math.floor((e.y() - 58) / 22);
        if (e.button() != 0 || r < 0 || r > 2 || e.x() < x0() - 4 || e.x() > x0() + BREITE + 4) return false;
        hsb[r] = (float) Math.clamp((e.x() - x0()) / (BREITE - 1), 0, 1);
        Einstellungen.farben[ziel] = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]) & 0xFFFFFF;
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return regler(event) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return regler(event) || super.mouseDragged(event, dx, dy);
    }

    @Override
    public void onClose() {
        Einstellungen.speichern();
        minecraft.gui.setScreen(zurueck);
    }
}
