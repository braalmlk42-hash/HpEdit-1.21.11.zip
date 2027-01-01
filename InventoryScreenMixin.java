package com.example.hovertotem.mixin;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractContainerScreen<InventoryMenu> {
    private InventoryScreenMixin(InventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    // runs every frame
    @Inject(method = "render", at = @At("TAIL"))
    private void hovertotem$move(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (minecraft == null || minecraft.player == null || minecraft.gameMode == null) return;
        if (!menu.getCarried().isEmpty()) return;

        // offhand first (button 40), then hotbar slot 6 (button 5, menu slot 41) if empty
        int button;
        if (!minecraft.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) button = 40;
        else if (menu.getSlot(41).getItem().isEmpty()) button = 5;
        else return;

        // 9-44: main inventory and hotbar
        for (int i = 9; i <= 44; i++) {
            if (!menu.getSlot(i).getItem().is(Items.TOTEM_OF_UNDYING)) continue;
            // move the cursor to the center of the totem's slot
            Slot slot = menu.getSlot(i);
            Window window = minecraft.getWindow();
            double x = (leftPos + slot.x + 8) * (double) window.getScreenWidth() / window.getGuiScaledWidth();
            double y = (topPos + slot.y + 8) * (double) window.getScreenHeight() / window.getGuiScaledHeight();
            GLFW.glfwSetCursorPos(window.handle(), x, y);
            minecraft.gameMode.handleInventoryMouseClick(
                    menu.containerId, i, button, ClickType.SWAP, minecraft.player);
            return;
        }
    }
}
