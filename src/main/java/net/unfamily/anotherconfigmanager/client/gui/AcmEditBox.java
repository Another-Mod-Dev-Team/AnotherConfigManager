package net.unfamily.anotherconfigmanager.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Edit box with right-click clear (useful for search fields).
 */
public class AcmEditBox extends EditBox {
    public AcmEditBox(Font font, int x, int y, int width, int height, Component message) {
        super(font, x, y, width, height, message);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.visible && this.active && this.isMouseOver(event.x(), event.y()) && event.button() == 1) {
            if (!this.getValue().isEmpty()) {
                this.setValue("");
                AcmUi.playClick();
            }
            this.setFocused(true);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
