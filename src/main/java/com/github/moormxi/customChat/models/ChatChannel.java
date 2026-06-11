package com.github.moormxi.customChat.models;

public class ChatChannel {
    private final String id;
    private final String prefix;
    private final String permission;
    private final boolean local;
    private final double radius;
    private final String format;

    public ChatChannel(String id, String prefix, String permission, boolean local, double radius, String format) {
        this.id = id;
        this.prefix = prefix;
        this.permission = permission;
        this.local = local;
        this.radius = radius;
        this.format = format;
    }

    public String getId() {
        return id;
    }

    public String getPrefix() {
        return prefix;
    }

    public String getPermission() {
        return permission;
    }

    public boolean isLocal() {
        return local;
    }

    public double getRadius() {
        return radius;
    }

    public String getFormat() {
        return format;
    }
}
