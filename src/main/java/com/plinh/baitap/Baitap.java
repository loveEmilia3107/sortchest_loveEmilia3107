package com.plinh.baitap;

import com.mojang.logging.LogUtils;
import com.plinh.baitap.config.KhaiBaoBienConfig;
import com.plinh.baitap.network.ModMessages;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Baitap.MOD_ID)
public final class Baitap{
    public static final String MOD_ID = "baitap";
    public static final Logger log = LogUtils.getLogger();
    private static boolean init;

    private void setup(FMLCommonSetupEvent event){
        event.enqueueWork(() -> {
            ModMessages.register();
            log.info("Baitap: Dang ki ModMessages thanh cong!");
        });
    }
    public Baitap(){
        KhaiBaoBienConfig.load();
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
    }
    private static synchronized void setInit(){
        if(init){
            return;
        } init = true;
    }
    public static void thongtin(String msg, Object ... arg){
        log.info("Baitap: "+ msg, arg);
    }
    public static void thongtincanhbao(String msg, Object ... arg){
        log.warn("Baitap: "+ msg, arg);
    }
    public static void loi(String msg, Object ... arg){
        log.error("Baitap: "+ msg, arg);
    }
}