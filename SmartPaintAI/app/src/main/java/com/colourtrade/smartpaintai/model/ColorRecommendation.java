package com.colourtrade.smartpaintai.model;

public class ColorRecommendation {
    private final int id;
    private final String roomType;
    private final String baseHex;
    private final String paletteTitle;
    private final String harmonyType;
    private final String hex1;
    private final String hex2;
    private final String colorNames;
    private final String createdAt;

    public ColorRecommendation(int id, String roomType, String baseHex, String paletteTitle,
                               String harmonyType, String hex1, String hex2,
                               String colorNames, String createdAt) {
        this.id = id;
        this.roomType = roomType;
        this.baseHex = baseHex;
        this.paletteTitle = paletteTitle;
        this.harmonyType = harmonyType;
        this.hex1 = hex1;
        this.hex2 = hex2;
        this.colorNames = colorNames;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getRoomType() { return roomType; }
    public String getBaseHex() { return baseHex; }
    public String getPaletteTitle() { return paletteTitle; }
    public String getHarmonyType() { return harmonyType; }
    public String getHex1() { return hex1; }
    public String getHex2() { return hex2; }
    public String getColorNames() { return colorNames; }
    public String getCreatedAt() { return createdAt; }
}
