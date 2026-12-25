package au.com.mono.launcher;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Evaluates the sums people type into app search, like "12*7+3", "15% of 80" or "(2+3)^2".
 * Returns null for anything that isn't clearly a calculation so ordinary app searches are left alone.
 */
final class QuickCalc {
    private final String s;
    private int pos;

    private QuickCalc(String s) {
        this.s = s;
    }

    static String answer(String input) {
        Double v = evaluate(input);
        return v == null ? null : format(v);
    }

    static Double evaluate(String input) {
        if (input == null) return null;
        String t = input.trim().toLowerCase(Locale.ROOT)
                .replace('×', '*').replace('÷', '/').replace('−', '-').replace(",", "")
                .replaceAll("\\s+", " ");
        if (t.endsWith("=")) t = t.substring(0, t.length() - 1).trim();
        // "15% of 80" reads naturally, so turn it into 15/100*80.
        t = t.replaceAll("([0-9.]+)\\s*% of\\s*", "($1/100)*");
        t = t.replaceAll("(?<=[0-9)]) ?x ?(?=[0-9(])", "*").replace(" ", "");
        if (t.isEmpty() || !t.matches("[0-9.+\\-*/^%()]+")) return null;
        if (!t.matches(".*[0-9].*") || !t.matches(".*[0-9)][+\\-*/^%].*")) return null;
        try {
            QuickCalc c = new QuickCalc(t);
            double v = c.sum();
            if (c.pos != t.length() || Double.isNaN(v) || Double.isInfinite(v)) return null;
            return v;
        } catch (RuntimeException e) {
            return null;
        }
    }

    static String format(double v) {
        if (Math.abs(v) >= 1e15 || (v != 0 && Math.abs(v) < 1e-9)) {
            return String.format(Locale.ROOT, "%.6g", v);
        }
        BigDecimal d = new BigDecimal(v).setScale(10, BigDecimal.ROUND_HALF_UP).stripTrailingZeros();
        String plain = d.toPlainString();
        return plain.equals("-0") ? "0" : plain;
    }

    private char peek() {
        return pos < s.length() ? s.charAt(pos) : '\0';
    }

    private double sum() {
        double v = product();
        while (true) {
            char c = peek();
            if (c == '+') { pos++; v += product(); }
            else if (c == '-') { pos++; v -= product(); }
            else return v;
        }
    }

    private double product() {
        double v = power();
        while (true) {
            char c = peek();
            if (c == '*') { pos++; v *= power(); }
            else if (c == '/') { pos++; v /= power(); }
            else if (c == '(') { v *= power(); }
            else return v;
        }
    }

    private double power() {
        double base = unary();
        if (peek() == '^') {
            pos++;
            return Math.pow(base, power());
        }
        return base;
    }

    private double unary() {
        if (peek() == '-') { pos++; return -unary(); }
        if (peek() == '+') { pos++; return unary(); }
        double v = atom();
        while (peek() == '%') { pos++; v /= 100; }
        return v;
    }

    private double atom() {
        if (peek() == '(') {
            pos++;
            double v = sum();
            if (peek() != ')') throw new IllegalArgumentException("missing )");
            pos++;
            return v;
        }
        int start = pos;
        while (Character.isDigit(peek()) || peek() == '.') pos++;
        if (start == pos) throw new IllegalArgumentException("number expected");
        return Double.parseDouble(s.substring(start, pos));
    }
}
