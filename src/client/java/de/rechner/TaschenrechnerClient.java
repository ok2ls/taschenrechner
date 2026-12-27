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
        {"k", "m", "b", "( )"}, {"←", "C", "%", "÷"}, {"7", "8", "9", "×"},
        {"4", "5", "6", "-"}, {"1", "2", "3", "+"}, {"√", "0", ",", "="}};
    private static final String[][] ERWEITERT = {
        {"sin", "cos", "tan", "π"}, {"^", "±", "Ans", "( )"}, {"k", "m", "b", "("},
        {"←", "C", "%", "÷"}, {"7", "8", "9", "×"},
        {"4", "5", "6", "-"}, {"1", "2", "3", "+"}, {"√", "0", ",", "="}};
    private static final int B = 22, H = 18, RAND = 5, ANZEIGE = 52;
    private static String verlauf = "";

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

    private static int mix(int a, int b, float t) {
        int r = 0;
        for (int sh = 0; sh <= 16; sh += 8) {
            r |= (int) ((a >> sh & 255) * (1 - t) + (b >> sh & 255) * t) << sh;
        }
        return 0xFF000000 | r;
    }

    /** Abgerundetes Rechteck mit senkrechtem Farbverlauf */
    private static void rund(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int oben, int unten) {
        for (int z = 0; z < h; z++) {
            double d = radius - 0.5 - Math.min(z, h - 1 - z);
            int ein = d > 0 ? (int) Math.round(radius - Math.sqrt(radius * radius - d * d)) : 0;
            g.fill(x + ein, y + z, x + w - ein, y + z + 1, mix(oben, unten, z / (float) h));
        }
    }

    private static void rechts(GuiGraphicsExtractor g, Font font, String t, int ende, int y, int breite, int farbe) {
        while (font.width(t) > breite) t = t.substring(1);
        g.text(font, t, ende - font.width(t), y, farbe, false);
    }

    private static void zeichnen(Screen s, GuiGraphicsExtractor g, int mx, int my) {
        int[] f = feld(s);
        Font font = Minecraft.getInstance().font;
        int[] c = Einstellungen.farben;
        int schrift = 0xFF000000 | c[5];
        int grau = mix(c[5], c[0], 0.4F);
        rund(g, f[0] - 1, f[1] - 1, f[2] + 2, f[3] + 2, 9, c[6], c[6]);
        rund(g, f[0], f[1], f[2], f[3], 8, c[0], c[1]);

        int ende = f[0] + f[2] - RAND, platz = f[2] - RAND * 2;
        g.text(font, "Σ Rechner", f[0] + RAND + 2, f[1] + 6, schrift, false);
        g.text(font, "⚙", ende - font.width("⚙") - 2, f[1] + 6, schrift, false);
        rechts(g, font, Rechnen.schoen(verlauf), ende, f[1] + 19, platz, grau);
        String zeige = eingabe.isEmpty() ? "0" : eingabe.equals("Fehler") ? eingabe : Rechnen.schoen(eingabe);
        rechts(g, font, zeige, ende, f[1] + 33, platz, schrift);
        rechts(g, font, Rechnen.einheit(eingabe), ende, f[1] + 44, platz, grau);

        String[][] l = layout();
        for (int z = 0; z < l.length; z++) {
            for (int sp = 0; sp < l[z].length; sp++) {
                String t = l[z][sp];
                int x = f[0] + RAND + sp * B;
                int y = f[1] + RAND * 2 + ANZEIGE + z * H;
                boolean maus = mx >= x && mx < x + B && my >= y && my < y + H;
                int farbe = t.equals("=") ? c[4] : "÷×-+←C%".contains(t) ? c[3] : c[2];
                if (maus) farbe = mix(farbe, 0xFFFFFF, 0.25F);
                rund(g, x + 2, y + 1, B - 4, H - 2, 8, mix(farbe, 0xFFFFFF, 0.1F), farbe);
                // Auf hellen Tasten dunkle Schrift, damit man sie lesen kann
                boolean hell = (farbe >> 16 & 255) + (farbe >> 8 & 255) * 2 + (farbe & 255) > 600;
                g.text(font, t, x + (B - font.width(t)) / 2, y + 5, hell ? 0xFF202020 : schrift, false);
            }
        }
    }

    private static void klick(Screen s, double mx, double my) {
        int[] f = feld(s);
        double rx = mx - f[0] - RAND;
        double ry = my - f[1] - RAND * 2 - ANZEIGE;
        String[][] l = layout();
        if (my < f[1] + 18 && mx > f[0] + f[2] - 20) {
            druecken(s, "⚙");
            return;
        }
        if (rx < 0 || ry < 0 || (int) (ry / H) >= l.length || (int) (rx / B) >= l[0].length) return;
        druecken(s, l[(int) (ry / H)][(int) (rx / B)]);
    }

    private static void druecken(Screen s, String t) {
        if (eingabe.equals("Fehler")) eingabe = "";
        switch (t) {
            case "⚙" -> Minecraft.getInstance().gui.setScreen(new EinstellungsMenue(s));
            case "C" -> { eingabe = ""; verlauf = ""; }
            case "( )" -> {
                long offen = eingabe.chars().filter(x -> x == '(').count() - eingabe.chars().filter(x -> x == ')').count();
                boolean zu = offen > 0 && !eingabe.isEmpty() && !"+-×÷^(".contains(eingabe.substring(eingabe.length() - 1));
                eingabe += zu ? ")" : "(";
            }
            case "←" -> eingabe = eingabe.isEmpty() ? "" : eingabe.substring(0, eingabe.length() - 1);
            case "=" -> {
                if (eingabe.isEmpty()) return;
                verlauf = eingabe + " =";
                eingabe = Rechnen.ergebnis(eingabe);
                if (!eingabe.equals("Fehler")) letztes = eingabe;
                fertig = true;
                return;
            }
            case "±" -> eingabe = eingabe.startsWith("-(") && eingabe.endsWith(")")
                    ? eingabe.substring(2, eingabe.length() - 1) : "-(" + eingabe + ")";
            default -> {
                // Nach "=" beginnt eine Zahl neu, ein Rechenzeichen rechnet weiter
                if (fertig && !"+-×÷^%)kmb".contains(t)) eingabe = "";
                eingabe += switch (t) {
                    case "sin", "cos", "tan", "√" -> t + "(";
                    case "," -> ".";
                    case "Ans" -> "(" + letztes + ")";
                    default -> t;
                };
            }
        }
        if (!t.equals("⚙")) fertig = false;
    }
}
