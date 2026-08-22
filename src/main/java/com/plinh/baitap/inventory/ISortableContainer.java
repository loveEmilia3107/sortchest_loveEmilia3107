package com.plinh.baitap.inventory;

public interface ISortableContainer {
    // Hàm lấy ra số ô slot thực sự thuộc về Rương (bỏ qua túi đồ Player)
    int getContainerSize();
    // Hàm thực hiện Sort
    void sortContainer(CheDoLoc mode);
}