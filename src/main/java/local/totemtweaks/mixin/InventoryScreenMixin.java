package local.totemtweaks.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class InventoryScreenMixin {
    @Inject(method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V", at = @At("HEAD"), cancellable = true)
    private void totemtweaks$manualSwap(Slot slot, int slotId, int button, SlotActionType action, CallbackInfo ci) {
        System.out.println("[ManualTotemSwap] Click: action=" + action + ", button=" + button + ", slot=" + slotId);
        if (!((Object)this instanceof InventoryScreen)) return;
        if (action != SlotActionType.QUICK_MOVE || button != 0 || slot == null || slotId < 0) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.interactionManager == null) return;
        if (!slot.getStack().isOf(Items.TOTEM_OF_UNDYING) || !client.player.getOffHandStack().isEmpty()) return;
        client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, slotId, 40, SlotActionType.SWAP, client.player);
        ci.cancel();
    }
}
