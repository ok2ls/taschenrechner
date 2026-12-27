package de.rechner;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Einstellungen {
    public static final String[] NAMEN = {"Dunkelgrau", "Schwarz", "Grau", "Blau", "Grün", "Rot", "Lila", "Weiß", "Gelb"};
    public static final int[] FARBEN = {0xFF2B2B2B, 0xFF101010, 0xFF555555, 0xFF1F3A5F, 0xFF1F4D2B, 0xFF5F1F1F, 0xFF3D1F5F, 0xFFFFFFFF, 0xFFFFD54A};

    public static int hintergrund = 0, tasten = 1, schrift = 7;
    public static boolean erweitert = false;

    private static Path datei() {
        return FabricLoader.getInstance().getConfigDir().resolve("taschenrechner.properties");
    }

    public static void laden() {
        try (var in = Files.newInputStream(datei())) {
            Properties p = new Properties();
            p.load(in);
            hintergrund = farbe(p, "hintergrund", 0);
            tasten = farbe(p, "tasten", 1);
            schrift = farbe(p, "schrift", 7);
            erweitert = Boolean.parseBoolean(p.getProperty("erweitert"));
        } catch (IOException | NumberFormatException ignored) {
            // Beim ersten Start gibt es noch keine Datei
        }
    }

    private static int farbe(Properties p, String name, int standard) {
        return Math.floorMod(Integer.parseInt(p.getProperty(name, "" + standard)), FARBEN.length);
    }

    public static void speichern() {
        Properties p = new Properties();
        p.setProperty("hintergrund", "" + hintergrund);
        p.setProperty("tasten", "" + tasten);
        p.setProperty("schrift", "" + schrift);
        p.setProperty("erweitert", "" + erweitert);
        try (var out = Files.newOutputStream(datei())) {
            p.store(out, "Taschenrechner");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
