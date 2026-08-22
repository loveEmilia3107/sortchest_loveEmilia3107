package com.plinh.baitap.inventory;
import java.util.Locale;

public enum CheDoLoc {
    CATEGORY("C", "Category"),
    NAME("A", "Name"),
    MOD("M", "Mod"),
    COUNT("#", "Count"),
    TAGS("T", "Tags");

    private final String nhan;
    private final String hienthi;

    CheDoLoc(String nhan, String hienthi){
        this.nhan = nhan;
        this.hienthi = hienthi;
    }

    public String nhan(){
        return this.nhan;
    }
    public String hienthi(){
        return this.hienthi;
    }
    public CheDoLoc next(){
        CheDoLoc[] giatri = values();
        return giatri[(this.ordinal()+1) % values().length];
    }
    public static CheDoLoc BienSapXep(String ten){
        if(ten==null || ten.isBlank()){
            return CATEGORY;
        } try{
            return CheDoLoc.valueOf(ten.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return CATEGORY;
        }
    }
}