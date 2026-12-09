package local.totemtweaks.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class InventoryScreenMixin {

    @Inject(method = "clickSlot", at = @At("HEAD"), cancellable = true)
    private void manualTotemSwap(
            int syncId, int slotId, int button,
            SlotActionType action, PlayerEntity player,
            CallbackInfo ci) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (!client.isInSingleplayer()) {
            var server = client.getCurrentServerEntry();

            if (server == null ||
                !server.address.equalsIgnoreCase(
                    "pojavprac.nextyhost.fun")) {
                return;
            }
        }

        if (!(client.currentScreen instanceof InventoryScreen)) return;
        if (action != SlotActionType.QUICK_MOVE) return;
        if (button != 0) return;
        if (slotId < 9 || slotId > 44) return;
        if (!player.getOffHandStack().isEmpty()) return;

        if (!player.currentScreenHandler.getSlot(slotId)
                .getStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        client.interactionManager.clickSlot(
                syncId, slotId, 40,
                SlotActionType.SWAP, player);

        ci.cancel();
    }
}
