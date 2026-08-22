package com.plinh.baitap.network;

import com.plinh.baitap.Baitap;
import com.plinh.baitap.inventory.CheDoLoc;
import com.plinh.baitap.inventory.ISortableContainer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.w3c.dom.css.CSS2Properties;

import java.util.function.Supplier;

public class C2SSortPacket {
    private final CheDoLoc mode;

    public C2SSortPacket(){
        this.mode = CheDoLoc.CATEGORY;
    }

    public C2SSortPacket(CheDoLoc mode) {
        this.mode = mode != null ? mode : CheDoLoc.CATEGORY;
    }
    // Hàm đọc dữ liệu từ ByteBuf (dùng khi Server nhận gói tin)
    public C2SSortPacket(FriendlyByteBuf buf) {
        this.mode = buf.readEnum(CheDoLoc.class);
    }
    // Ghi dữ liệu vào ByteBuf để gửi qua mạng
    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(this.mode);
    }
    // Xử lý logic phía SERVER khi nhận được Packet
    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            // Đảm bảo code chạy trên Server Thread
            ServerPlayer player = context.getSender();
            if (player != null && player.containerMenu != null) {
                if(player.containerMenu instanceof ISortableContainer){
                    ISortableContainer container = (ISortableContainer) player.containerMenu;
                    Baitap.thongtin("Server dang sort che do: "+this.mode.name());
                    container.sortContainer(this.mode);
                }
            }
        });
        return true;
    }
}