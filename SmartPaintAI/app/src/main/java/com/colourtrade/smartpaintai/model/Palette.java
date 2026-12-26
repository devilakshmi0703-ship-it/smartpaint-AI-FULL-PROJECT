package com.colourtrade.smartpaintai.model;

public class Palette {
    private String title;
    private String colors;
    private String hex1;
    private String hex2;

    public Palette(String title, String colors, String hex1, String hex2) {
        this.title = title;
        this.colors = colors;
        this.hex1 = hex1;
        this.hex2 = hex2;
    }

    public String getTitle() { return title; }
    public String getColors() { return colors; }
    public String getHex1() { return hex1; }
    public String getHex2() { return hex2; }
}
