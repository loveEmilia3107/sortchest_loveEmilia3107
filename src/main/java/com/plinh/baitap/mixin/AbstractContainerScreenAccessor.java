package com.plinh.baitap.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={AbstractContainerScreen.class})
public interface AbstractContainerScreenAccessor {
    @Accessor(value="leftPos")
    int getLeftPos();

    @Accessor(value="topPos")
    int getTopPos();

    @Accessor(value="imageWidth")
    int getImageWidth();
}