package com.plinh.baitap.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.plinh.baitap.Baitap;
import com.plinh.baitap.config.Config1;
import com.plinh.baitap.config.KhaiBaoBienConfig;
import com.plinh.baitap.inventory.CheDoLoc;
import com.plinh.baitap.mixin.AbstractContainerScreenAccessor;
import com.plinh.baitap.network.ModMessages;
import com.plinh.baitap.network.C2SSortPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.TextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Baitap.MOD_ID, value = Dist.CLIENT)
public class DangKyNut {
    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.InitScreenEvent.Post ev) {
        if (!(ev.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }
        if (!(KhaiBaoBienConfig.get().enableButtons)) {
            return;
        }
        if (!(screen instanceof ContainerScreen)) {
            return;
        }
        AbstractContainerScreenAccessor acc = (AbstractContainerScreenAccessor) screen;

        int cR = 17; // Chiều rộng mỗi nút
        int cCao = 17;  // Chiều cao mỗi nút
         int padding_top = -14;  // căn lề trên
        int padding_right = 50; // căn lề phải
        int tongRongCumNut = cR * 2 + 2;

        int btnX = acc.getLeftPos() + acc.getImageWidth() - tongRongCumNut - padding_right + KhaiBaoBienConfig.get().buttonOffsetX;
        int btnY = acc.getTopPos() + padding_top + KhaiBaoBienConfig.get().buttonOffsetY;

        TextComponent lbb = (TextComponent) new TextComponent("↕S").withStyle(ChatFormatting.BOLD);
        nut bt = new nut(btnX, btnY, cR, cCao,
                lbb,
                new Button.OnPress() {
            @Override
            public void onPress(Button btn) {
                try {
                    CheDoLoc mode = CheDoLoc.BienSapXep(KhaiBaoBienConfig.get().sortMode);
                    if (mode == null) {
                        Baitap.thongtincanhbao("CheDoLoc khong hop le! Bat dau sd che do mac dinh!");
                        mode = CheDoLoc.CATEGORY;
                    }
                    ModMessages.sendToServer(new C2SSortPacket(mode));
                    Baitap.thongtin("Che do loc: {}", mode);
                } catch (Exception e) {
                    Baitap.loi("Loi khi gui C2SSortPacket len server!", e);
                }
            }
        },
                new Button.OnTooltip() {
                    @Override
                    public void onTooltip(Button button, PoseStack poseStack, int mouseX, int mouseY) {
                        screen.renderTooltip(poseStack, new TextComponent("Sort chest"), mouseX, mouseY);
                    }
                });

        CheDoLoc initialMode = CheDoLoc.BienSapXep(KhaiBaoBienConfig.get().sortMode);
        if (initialMode == null) {
            initialMode = CheDoLoc.CATEGORY; // Fallback an toàn nếu config rác
        }
        // Đặt nút chuyển đổi mode (15x15) nằm NGAY BÊN PHẢI nút Sort, lùi xuống 1px để căn giữa
        int btnX_cd = btnX + cR + 3;
        int btnY_cd = btnY + 2;
        Button chuyendoi = new Button(btnX_cd, btnY_cd, cR-4, cCao-4,
                new TextComponent(initialMode.nhan()),
                new Button.OnPress() {
                    @Override
                    public void onPress(Button btn) {
                        try {
                            Config1 cfg = KhaiBaoBienConfig.get();
                            CheDoLoc crM = CheDoLoc.BienSapXep(cfg.sortMode);
                            if (crM == null) {
                                Baitap.thongtincanhbao("Phat hien SortMode trong Config bi null khi bam chuyen doi!");
                                crM = CheDoLoc.CATEGORY;
                            }
                            CheDoLoc nextMode = crM.next();
                            // 1. Cập nhật config
                            cfg.sortMode = nextMode.name();
                            KhaiBaoBienConfig.set(cfg);

                            // 2. Đổi nhãn hiển thị trên mặt nút lập tức
                            btn.setMessage(new TextComponent(nextMode.nhan()));

                            Baitap.thongtin("Chuyen doi che do loc sang: {}", nextMode.name());
                        } catch (Exception e) {
                            Baitap.loi("Khong the cap nhat config hoac doi Label nut bam!", e);
                        }
                    }
                },
                new Button.OnTooltip() {
                    @Override
                    public void onTooltip(Button button, PoseStack poseStack, int mouseX, int mouseY) {
                        // Hiển thị Tooltip giải thích chế độ hiện tại khi di chuột vào nút
                        CheDoLoc curMode = CheDoLoc.BienSapXep(KhaiBaoBienConfig.get().sortMode);
                        String modeName = (curMode != null) ? curMode.name() : "Unkown";
                        screen.renderTooltip(poseStack, new TextComponent("Sort MODE: " + modeName), mouseX, mouseY);
                    }
                }
        );
        ev.addListener(chuyendoi);
        ev.addListener(bt);
    }
}
