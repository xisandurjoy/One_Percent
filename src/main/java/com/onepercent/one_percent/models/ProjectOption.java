package com.onepercent.one_percent.models;

public class ProjectOption {
    private final int id;
    private final String name;

    public ProjectOption(int id, String name) {
        this.id = id; this.name = name;
    }
    public int getId() { return id; }
    public String getName() { return name; }

    @Override public String toString() { return name; }
}