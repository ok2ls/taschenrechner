package de.rechner;

/** Wertet Ausdruecke aus: Punkt vor Strich, Klammern, Potenzen, Wurzel, sin/cos/tan (Grad). */
public final class Rechnen {
    private final String s;
    private int i;

    private Rechnen(String s) { this.s = s; }

    public static String ergebnis(String ausdruck) {
        try {
            Rechnen r = new Rechnen(ausdruck);
            double v = r.summe();
            if (r.i < r.s.length() || !Double.isFinite(v)) return "Fehler";
            if (Math.abs(v) < 1e-10) return "0";
            return new java.math.BigDecimal(v).round(new java.math.MathContext(14))
                    .stripTrailingZeros().toPlainString();
        } catch (RuntimeException e) {
            return "Fehler";
        }
    }

    private boolean nimm(String t) {
        if (!s.startsWith(t, i)) return false;
        i += t.length();
        return true;
    }

    private double summe() {
        double v = produkt();
        while (true) {
            if (nimm("+")) v += produkt();
            else if (nimm("-")) v -= produkt();
            else return v;
        }
    }

    private double produkt() {
        double v = vorzeichen();
        while (true) {
            if (nimm("×")) v *= vorzeichen();
            else if (nimm("÷")) v /= vorzeichen();
            else return v;
        }
    }

    private double vorzeichen() {
        if (nimm("-")) return -vorzeichen();
        return potenz();
    }

    private double potenz() {
        double v = wert();
        while (nimm("%")) v /= 100;
        return nimm("^") ? Math.pow(v, vorzeichen()) : v;
    }

    private double wert() {
        if (nimm("(")) {
            double v = summe();
            nimm(")");
            return v;
        }
        if (nimm("√")) return Math.sqrt(potenz());
        if (nimm("π")) return Math.PI;
        if (nimm("sin")) return Math.sin(Math.toRadians(wert()));
        if (nimm("cos")) return Math.cos(Math.toRadians(wert()));
        if (nimm("tan")) return Math.tan(Math.toRadians(wert()));
        int start = i;
        while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) i++;
        double v = Double.parseDouble(s.substring(start, i));
        if (nimm("k")) return v * 1e3;
        if (nimm("m")) return v * 1e6;
        if (nimm("b")) return v * 1e9;
        return v;
    }

    /** 100000.5 wird zu 100.000,5 */
    public static String schoen(String roh) {
        var m = java.util.regex.Pattern.compile("(\\d+)(\\.\\d*)?").matcher(roh);
        return m.replaceAll(t -> t.group(1).replaceAll("(?<=\\d)(?=(\\d{3})+$)", ".")
                + (t.group(2) == null ? "" : "," + t.group(2).substring(1)));
    }

    /** Kurzform fuer grosse Zahlen, z. B. "2,5 Millionen" */
    public static String einheit(String roh) {
        try {
            double v = Double.parseDouble(roh);
            String[] namen = {"Tausend", "Mio.", "Mrd.", "Billionen", "Billiarden"};
            int n = (int) Math.floor(Math.log10(Math.abs(v)) / 3);
            if (n < 1) return "";
            n = Math.min(n, namen.length);
            return String.format(java.util.Locale.GERMANY, "%.2f %s", v / Math.pow(1000, n), namen[n - 1]);
        } catch (NumberFormatException e) {
            return "";
        }
    }
}
