package com.plinh.baitap.config;

import com.plinh.baitap.inventory.CheDoLoc;

public final class Config1 {
    public boolean enableButtons = true;
    public boolean enableKeybinds = true;
    public boolean instantMode = true;
    public int clickDelayTicks = 1;
    public int buttonOffsetX = 4;
    public int buttonOffsetY = 4;
    public String sortMode = "CATEGORY";

    public static Config1 defaults() {
        return new Config1();
    }

    public Config1 copy() {
        Config1 copy = new Config1();
        copy.enableButtons = this.enableButtons;
        copy.enableKeybinds = this.enableKeybinds;
        copy.instantMode = this.instantMode;
        copy.clickDelayTicks = this.clickDelayTicks;
        copy.buttonOffsetX = this.buttonOffsetX;
        copy.buttonOffsetY = this.buttonOffsetY;
        copy.sortMode = this.sortMode;
        return copy;
    }

    public void clamp() {
        this.clickDelayTicks = Math.max(1, Math.min(2, this.clickDelayTicks));
        this.buttonOffsetX = Math.max(-80, Math.min(80, this.buttonOffsetX));
        this.buttonOffsetY = Math.max(-80, Math.min(80, this.buttonOffsetY));
        this.sortMode = CheDoLoc.BienSapXep(this.sortMode).name();
    }
}
