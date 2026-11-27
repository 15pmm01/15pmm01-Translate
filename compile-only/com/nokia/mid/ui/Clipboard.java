package com.nokia.mid.ui;

// Signatures of the optional handset API. This stub is excluded from the MIDlet.
public final class Clipboard {
    private Clipboard() {}
    public static native void copyToClipboard(String text);
    public static native String copyFromClipboard();
}
