package com.zyrod.client.module;

public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    RENDER("Render"),
    PLAYER("Player");

    public final String displayName;

    Category(String displayName) { this.displayName = displayName; }
}
