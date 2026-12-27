package de.rechner;

import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EinstellungsMenue extends Screen {
    private final Screen zurueck;

    public EinstellungsMenue(Screen zurueck) {
        super(Component.literal("Taschenrechner"));
        this.zurueck = zurueck;
    }

    @Override
    protected void init() {
        knopf(0, () -> "Hintergrund: " + Einstellungen.NAMEN[Einstellungen.hintergrund],
                () -> Einstellungen.hintergrund = weiter(Einstellungen.hintergrund));
        knopf(1, () -> "Tasten: " + Einstellungen.NAMEN[Einstellungen.tasten],
                () -> Einstellungen.tasten = weiter(Einstellungen.tasten));
        knopf(2, () -> "Schrift: " + Einstellungen.NAMEN[Einstellungen.schrift],
                () -> Einstellungen.schrift = weiter(Einstellungen.schrift));
        knopf(3, () -> "Modus: " + (Einstellungen.erweitert ? "Erweitert" : "Einfach"),
                () -> Einstellungen.erweitert = !Einstellungen.erweitert);
        knopf(5, () -> "Fertig", this::onClose);
    }

    private static int weiter(int f) {
        return (f + 1) % Einstellungen.FARBEN.length;
    }

    private void knopf(int zeile, Supplier<String> text, Runnable aktion) {
        addRenderableWidget(Button.builder(Component.literal(text.get()), b -> {
            aktion.run();
            b.setMessage(Component.literal(text.get()));
        }).bounds(width / 2 - 100, height / 4 + zeile * 24, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.centeredText(font, title, width / 2, height / 4 - 20, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        Einstellungen.speichern();
        minecraft.gui.setScreen(zurueck);
    }
}
