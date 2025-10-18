package com.onepercent.one_percent.models;

public class TopProjectRow {
    private int id;
    private String name;
    private double value; // budget

    public TopProjectRow() {}
    public TopProjectRow(int id, String name, double value) {
        this.id = id; this.name = name; this.value = value;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name == null ? "" : name; }
    public void setName(String name) { this.name = name; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
}
