package top.outlands.mod_of_mending.compat.mixin.xaerominimap;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraftforge.client.input.TextInput;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import xaero.common.gui.GuiAddWaypoint;

import java.io.IOException;
import java.io.UncheckedIOException;

@Mixin(value = GuiAddWaypoint.class, remap = false)
public abstract class GuiAddWaypointMixin extends GuiScreen implements TextInput.Listener {
    @Shadow private GuiTextField nameTextField;
    @Shadow private GuiTextField initialTextField;

    @Override
    public void onCommittedText(String text) {
        if (!nameTextField.isFocused() && !initialTextField.isFocused()) return;

        // Outlands already wrote the text. Let Xaero sync the form and auto-initial
        // before the next draw restores the fields from the form.
        try {
            keyTyped('\0', Keyboard.KEY_NONE);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
