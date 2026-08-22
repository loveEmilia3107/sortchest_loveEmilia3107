package com.plinh.baitap.inventory;

public enum DanhMuc {
    BLOCKS, NATURAL, MATERIALS, TOOLS, WEAPONS, ARMOR, FOOD, POTIONS, REDSTONE, MISC;
    public int uutien(){
        return this.ordinal();
    }
}