package de.rechner;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Einstellungen {
    public static final String[] NAMEN = {"Verlauf oben", "Verlauf unten", "Zahlen", "Rechenzeichen", "Gleich", "Schrift", "Rahmen"};
    private static final int[] STANDARD = {0x4A1C24, 0x1A0B10, 0x4A3438, 0xF07C86, 0xF5C542, 0xFFFFFF, 0xB0606A};
    public static final int[] farben = STANDARD.clone();
    public static boolean erweitert = false;

    private static Path datei() {
        return FabricLoader.getInstance().getConfigDir().resolve("taschenrechner2.properties");
    }

    public static void zuruecksetzen() {
        System.arraycopy(STANDARD, 0, farben, 0, STANDARD.length);
    }

    public static void laden() {
        try (var in = Files.newInputStream(datei())) {
            Properties p = new Properties();
            p.load(in);
            for (int i = 0; i < farben.length; i++) {
                farben[i] = Integer.parseInt(p.getProperty("farbe" + i, "" + STANDARD[i])) & 0xFFFFFF;
            }
            erweitert = Boolean.parseBoolean(p.getProperty("erweitert"));
        } catch (IOException | NumberFormatException ignored) {
            // Beim ersten Start gibt es noch keine Datei
        }
    }

    public static void speichern() {
        Properties p = new Properties();
        for (int i = 0; i < farben.length; i++) p.setProperty("farbe" + i, "" + farben[i]);
        p.setProperty("erweitert", "" + erweitert);
        try (var out = Files.newOutputStream(datei())) {
            p.store(out, "Taschenrechner");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
