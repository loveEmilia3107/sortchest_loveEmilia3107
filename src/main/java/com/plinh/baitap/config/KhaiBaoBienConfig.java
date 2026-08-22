package com.plinh.baitap.config;

import com.plinh.baitap.Baitap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class KhaiBaoBienConfig {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final Path cfgPath = FMLPaths.CONFIGDIR.get().resolve("CheDoLoc.json");
    private static Config1 cfg = Config1.defaults();

    private KhaiBaoBienConfig(){}

    public static synchronized void load(){
        if(Files.exists(cfgPath)){
            try(BufferedReader rd = Files.newBufferedReader(cfgPath, StandardCharsets.UTF_8)){
                Config1 loaded = gson.fromJson(rd, Config1.class);
                cfg = (loaded == null) ? Config1.defaults() : loaded;
                cfg.clamp();
                saveInternal();
                return;
            } catch (IOException exception) {
                Baitap.log.warn("Sortchest load xit roi, xai defaults di!", exception);
            }
        } cfg = Config1.defaults();
        saveInternal();
    }
    public static synchronized Config1 get() {
        return cfg.copy();
    }
    public static synchronized void set(Config1 newConfig) {
        cfg = newConfig.copy();
        cfg.clamp();
        saveInternal();
    }

    private static void saveInternal() {
        try {
            Files.createDirectories(cfgPath.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(cfgPath, StandardCharsets.UTF_8)) {
                gson.toJson(cfg, writer);
            }
        } catch (IOException exception) {
            Baitap.log.error("Luu config sortchest that bai!", exception);
        }
    }

}
