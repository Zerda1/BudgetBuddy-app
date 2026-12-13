package com.budgetbuddy.common;

/**
 * Length rule for descriptions of transactions and recurring items. 255 characters
 * is the default column size in the database, so no migration is needed.
 */
public final class DescriptionRules {

    public static final int MAX_LENGTH = 255;
    public static final String TOO_LONG = "Die Beschreibung darf höchstens 255 Zeichen lang sein.";

    private DescriptionRules() {
    }

    /**
     * Collapses the spaces banks use as padding and cuts longer texts to
     * {@link #MAX_LENGTH} characters, ending with "…", so an import never fails on length.
     */
    public static String shorten(String text) {
        if (text == null) {
            return "";
        }
        String clean = text.replaceAll("\\s+", " ").trim();
        if (clean.length() <= MAX_LENGTH) {
            return clean;
        }
        return clean.substring(0, MAX_LENGTH - 1).trim() + "…";
    }
}
