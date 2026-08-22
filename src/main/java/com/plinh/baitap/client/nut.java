    package com.plinh.baitap.client;

    import com.mojang.blaze3d.vertex.PoseStack;
    import net.minecraft.client.gui.components.Button;
    import net.minecraft.network.chat.TextComponent;

    public class nut extends Button{
        // Constructor đầy đủ cả Label lẫn Tooltip
        public nut(int x, int y, int width, int height, TextComponent lbb, OnPress onPress, OnTooltip onTooltip) {
            super(x, y, width, height, lbb, onPress, onTooltip);
        }

        // (Tùy chọn) Thêm 1 Constructor phụ không cần Tooltip nếu muốn dùng linh hoạt
        public nut(int x, int y, int width, int height, TextComponent lbb, OnPress onPress) {
            super(x, y, width, height, lbb, onPress, NO_TOOLTIP);
        }

        @Override
        public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
            super.renderButton(poseStack, mouseX, mouseY, partialTick);
        }
    }
