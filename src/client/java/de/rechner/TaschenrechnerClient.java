package de.rechner;

import de.rechner.mixin.ContainerPosAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public class TaschenrechnerClient implements ClientModInitializer {
    private static final String[][] EINFACH = {
        {"C", "←", "⚙", "÷"}, {"7", "8", "9", "×"}, {"4", "5", "6", "-"},
        {"1", "2", "3", "+"}, {"±", "0", ".", "="}};
    private static final String[][] ERWEITERT = {
        {"(", ")", "^", "√", "%"}, {"sin", "cos", "tan", "π", "Ans"},
        {"7", "8", "9", "C", "←"}, {"4", "5", "6", "×", "÷"},
        {"1", "2", "3", "+", "-"}, {"±", "0", ".", "⚙", "="}};
    private static final int B = 20, H = 16, RAND = 4, ANZEIGE = 20;

    private static String eingabe = "";
    private static String letztes = "0";
    private static boolean fertig = false;

    @Override
    public void onInitializeClient() {
        Einstellungen.laden();
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof InventoryScreen) && !(screen instanceof CreativeModeInventoryScreen)) return;
            ScreenEvents.afterBackground(screen).register((s, g, mx, my, delta) -> zeichnen(s, g, mx, my));
            // Klicks auf den Rechner abfangen, sonst wirft Minecraft das gehaltene Item weg
            ScreenMouseEvents.allowMouseClick(screen).register((s, e) -> {
                if (!imFeld(s, e.x(), e.y())) return true;
                if (e.button() == 0) klick(s, e.x(), e.y());
                return false;
            });
            ScreenMouseEvents.allowMouseRelease(screen).register((s, e) -> !imFeld(s, e.x(), e.y()));
        });
    }

    private static String[][] layout() {
        return Einstellungen.erweitert ? ERWEITERT : EINFACH;
    }

    /** Position und Groesse: x, y, Breite, Hoehe */
    private static int[] feld(Screen s) {
        String[][] l = layout();
        int breite = l[0].length * B + RAND * 2;
        int hoehe = l.length * H + ANZEIGE + RAND * 3;
        var pos = (ContainerPosAccessor) s;
        int links = pos.rechner$left();
        // Offenes Rezeptbuch: Inventar ist verschoben, also links vom Buch zeichnen
        if (s instanceof InventoryScreen && links > (s.width - 176) / 2) links -= 152;
        return new int[] {Math.max(1, links - breite - 4), pos.rechner$top(), breite, hoehe};
    }

    private static boolean imFeld(Screen s, double mx, double my) {
        int[] f = feld(s);
        return mx >= f[0] && mx < f[0] + f[2] && my >= f[1] && my < f[1] + f[3];
    }

    private static void zeichnen(Screen s, GuiGraphicsExtractor g, int mx, int my) {
        int[] f = feld(s);
        Font font = Minecraft.getInstance().font;
        int text = Einstellungen.FARBEN[Einstellungen.schrift];
        g.fill(f[0], f[1], f[0] + f[2], f[1] + f[3], Einstellungen.FARBEN[Einstellungen.hintergrund]);
        g.outline(f[0], f[1], f[2], f[3], 0xFF000000);

        String zeige = eingabe.isEmpty() ? "0" : eingabe;
        while (font.width(zeige) > f[2] - RAND * 4) zeige = zeige.substring(1);
        g.fill(f[0] + RAND, f[1] + RAND, f[0] + f[2] - RAND, f[1] + RAND + ANZEIGE, 0xFF000000);
        g.text(font, zeige, f[0] + f[2] - RAND * 2 - font.width(zeige), f[1] + RAND + 6, 0xFFFFFFFF, false);

        String[][] l = layout();
        for (int z = 0; z < l.length; z++) {
            for (int sp = 0; sp < l[z].length; sp++) {
                int x = f[0] + RAND + sp * B;
                int y = f[1] + RAND * 2 + ANZEIGE + z * H;
                boolean maus = mx >= x && mx < x + B && my >= y && my < y + H;
                g.fill(x + 1, y + 1, x + B - 1, y + H - 1, Einstellungen.FARBEN[Einstellungen.tasten]);
                if (maus) g.outline(x + 1, y + 1, B - 2, H - 2, 0xFFFFFFFF);
                g.text(font, l[z][sp], x + (B - font.width(l[z][sp])) / 2, y + 4, text, false);
            }
        }
    }

    private static void klick(Screen s, double mx, double my) {
        int[] f = feld(s);
        double rx = mx - f[0] - RAND;
        double ry = my - f[1] - RAND * 2 - ANZEIGE;
        String[][] l = layout();
        if (rx < 0 || ry < 0 || (int) (ry / H) >= l.length || (int) (rx / B) >= l[0].length) return;
        druecken(s, l[(int) (ry / H)][(int) (rx / B)]);
    }

    private static void druecken(Screen s, String t) {
        if (eingabe.equals("Fehler")) eingabe = "";
        switch (t) {
            case "⚙" -> Minecraft.getInstance().gui.setScreen(new EinstellungsMenue(s));
            case "C" -> eingabe = "";
            case "←" -> eingabe = eingabe.isEmpty() ? "" : eingabe.substring(0, eingabe.length() - 1);
            case "=" -> {
                if (eingabe.isEmpty()) return;
                eingabe = Rechnen.ergebnis(eingabe);
                if (!eingabe.equals("Fehler")) letztes = eingabe;
                fertig = true;
                return;
            }
            case "±" -> eingabe = eingabe.startsWith("-(") && eingabe.endsWith(")")
                    ? eingabe.substring(2, eingabe.length() - 1) : "-(" + eingabe + ")";
            default -> {
                // Nach "=" beginnt eine Zahl neu, ein Rechenzeichen rechnet weiter
                if (fertig && !"+-×÷^%)".contains(t)) eingabe = "";
                eingabe += switch (t) {
                    case "sin", "cos", "tan", "√" -> t + "(";
                    case "Ans" -> "(" + letztes + ")";
                    default -> t;
                };
            }
        }
        if (!t.equals("⚙")) fertig = false;
    }
}
