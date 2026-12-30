package dev.twentyseven.client.module;

public enum ModuleCategory {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    RENDER("Visuals"),
    PLAYER("Player"),
    WORLD("World"),
    CLIENT("Client");

    private final String title;
    ModuleCategory(String title) { this.title = title; }
    public String title() { return title; }
}
