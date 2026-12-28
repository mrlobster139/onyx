package dev.onyx;

public enum Module {
    WATERMARK("Logo"),
    FPS("FPS"),
    PING("Ping"),
    COORDS("Coordinate"),
    KEYSTROKES("Tasti premuti"),
    ARMOR("Armatura"),
    SPRINT("Scatto automatico");

    public final String label;
    public boolean enabled = true;

    Module(String label) { this.label = label; }
}
