package au.com.mono.launcher;

/** Accent colours the person can pick in Settings → Look. Cyan is the original Mono look. */
final class Themes {
    static final String[] NAMES = {"Cyan", "Mint", "Sunset", "Violet", "Gold", "Rose", "Lime"};
    static final int[] ACCENTS = {0xff72e3ef, 0xff6ff2b4, 0xffff9a62, 0xffb69cff, 0xffffd166, 0xffff8fb8, 0xffd7f53c};

    static int accent(String name) {
        for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(name)) return ACCENTS[i];
        return ACCENTS[0];
    }
}
