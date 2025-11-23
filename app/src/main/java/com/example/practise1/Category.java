package com.example.practise1;

public class Category {
    private final int icon;
    private final String title;

    public Category(int icon, String title) {
        this.icon = icon;
        this.title = title;
    }
    public int getIcon() { return icon; }
    public String getTitle() { return title; }
}
