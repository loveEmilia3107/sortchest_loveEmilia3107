package com.plinh.baitap.mixin;

import com.plinh.baitap.inventory.CheDoLoc;
import com.plinh.baitap.inventory.ISortableContainer;
import com.plinh.baitap.inventory.ItemStackHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayList;
import java.util.List;

@Mixin(net.minecraft.world.inventory.AbstractContainerMenu.class)
public abstract class AbstractContainerMenu implements ISortableContainer {
    @Shadow
    @Final
    public NonNullList<Slot> slots;

    @Shadow
    public abstract void broadcastChanges();

    @Override
    public int getContainerSize() {
        int totalSlots = this.slots.size();
        return Math.max(0, totalSlots - 36);
    }

    @Override
    public void sortContainer(CheDoLoc mode) {
        int chestSize = getContainerSize();
        if (chestSize <= 0) return; // Nếu là giao diện không có rương thì bỏ qua

        // 1. Lấy danh sách item trong Rương ra
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < chestSize; i++) {
            items.add(this.slots.get(i).getItem().copy());
        }
        // 2. Đưa sang Helper xử lý (Gộp + Sắp xếp)
        ItemStackHelper.sort(items, mode);
        // 3. Đặt item đã xếp ngược lại vào Rương
        for (int i = 0; i < chestSize; i++) {
            this.slots.get(i).set(items.get(i));
        }
        // 4. Báo Server cập nhật lại UI cho Client
        this.broadcastChanges();
    }
}