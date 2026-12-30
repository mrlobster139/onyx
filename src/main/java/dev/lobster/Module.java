package dev.lobster;

public enum Module {
    WATERMARK("Logo", true),
    FPS("FPS", true),
    PING("Ping", true),
    COORDS("Coordinate", true),
    KEYSTROKES("Tasti premuti", true),
    ARMOR("Stato armatura", true),
    SPRINT("Scatto automatico", true),
    DURABILITY("Avviso durabilità", true),
    EFFECTS("Effetti pozioni", true),
    FULLBRIGHT("Fullbright", false),
    CHATBG("Sfondo chat", true),
    OUTLINE("Contorno blocco", true),
    FREELOOK("Freelook (Alt)", true),
    WAYPOINTS("Waypoint a schermo", true),
    SATURATION("Saturazione", true),
    USERS("Aragosta utenti", true),
    CPS("Contatore CPS", true),
    CROSSHAIR("Mirino custom", false),
    DEATH("Waypoint morte", true),
    WAYCOLORS("Colori waypoint", true),
    PROFILES("Profili", true);

    public final String label;
    public final boolean def;
    public boolean enabled;

    Module(String label, boolean def) {
        this.label = label;
        this.def = def;
        this.enabled = def;
    }
}
