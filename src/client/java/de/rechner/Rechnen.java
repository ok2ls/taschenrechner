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
            return new java.math.BigDecimal(v).round(new java.math.MathContext(10))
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
        return Double.parseDouble(s.substring(start, i));
    }
}
