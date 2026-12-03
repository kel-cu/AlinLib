package ru.kelcuprum.alinlib.gui.components.buttons;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
//#if MC >= 12109
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
//#endif
//#if MC >= 12106
import net.minecraft.client.renderer.RenderPipelines;
//#else
//$$ import net.minecraft.client.renderer.RenderType;
//#endif
import net.minecraft.network.chat.Component;
import ru.kelcuprum.alinlib.AlinLib;
import ru.kelcuprum.alinlib.gui.GuiUtils;
import ru.kelcuprum.alinlib.gui.components.Description;
import ru.kelcuprum.alinlib.gui.components.Resetable;
import ru.kelcuprum.alinlib.gui.components.builder.AbstractBuilder;
import ru.kelcuprum.alinlib.gui.components.builder.button.ButtonBuilder;
import ru.kelcuprum.alinlib.gui.components.text.TextBox;
import ru.kelcuprum.alinlib.gui.styles.AbstractStyle;
import ru.kelcuprum.alinlib.gui.toast.ToastBuilder;

import java.util.List;

import static ru.kelcuprum.alinlib.gui.Icons.RESET;

public class Button extends AbstractButton implements Description {
    public final AbstractBuilder builder;
    public Button(AbstractBuilder builder) {
        super(builder.getX(), builder.getY(), builder.getWidth(), builder.getHeight(), builder.getTitle());
        this.builder =  builder;
        this.active = builder.getActive();
        this.visible = builder.getVisible();
    }

    @Override
    public boolean isActive() {
        return builder.getActive();
    }

    // Изменение элементов в кнопке
    // С возвращением класса
    public Button setStyle(AbstractStyle style) {
        this.builder.setStyle(style);
        return this;
    }
    public Button setActive(boolean active){
        this.active = active;
        return this;
    }

    // Рендер
    @Override

    //#if MC < 12111
    //$$ public void renderWidget(GuiGraphicsExtractor GuiGraphicsExtractor, int mouseX, int mouseY, float partialTicks) {
        //#else
        public void extractContents(GuiGraphicsExtractor GuiGraphicsExtractor, int mouseX, int mouseY, float partialTicks) {
        //#endif
        if (visible) {
            renderBackground(GuiGraphicsExtractor, mouseX, mouseY, partialTicks);
            renderText(GuiGraphicsExtractor, mouseX, mouseY, partialTicks);
            //#if MC >= 12109
            if (this.isHovered()) {
                GuiGraphicsExtractor.requestCursor(this.isActive() ? CursorTypes.POINTING_HAND : CursorTypes.NOT_ALLOWED);
                if(builder.isShowDescriptionOnMouse && builder.description != null) GuiGraphicsExtractor.setTooltipForNextFrame(builder.description, mouseX, mouseY);
            }
            //#endif
        }
    }

    public void renderBackground(GuiGraphicsExtractor GuiGraphicsExtractor, int mouseX, int mouseY, float partialTicks){
        if(isResetable()){
            if(builder.getStyle() != null) this.builder.getStyle().renderBackground$widget(GuiGraphicsExtractor, getX(), getY(), getHeight(), getHeight(), this.active, this.isHoveredOrFocused(true, mouseX, mouseY));
            GuiGraphicsExtractor.blit(
                    //#if MC >= 12106
                    RenderPipelines.GUI_TEXTURED,
                    //#elseif MC >= 12102
                    //$$ RenderType::guiTextured,
                    //#endif
                    RESET, getX()+2, getY()+2, 0f, 0f, getHeight()-4, getHeight()-4, getHeight()-4, getHeight()-4);
            if(builder.getStyle() != null) this.builder.getStyle().renderBackground$widget(GuiGraphicsExtractor, getXComponent(), getY(), getWidthComponent(), getHeight(), this.active, this.isHoveredOrFocused(false, mouseX, mouseY));
        }
        else if(builder.getStyle() != null) this.builder.getStyle().renderBackground$widget(GuiGraphicsExtractor, getX(), getY(), getWidth(), getHeight(), this.active, this.isHoveredOrFocused());
    }
    public void renderSprite(GuiGraphicsExtractor GuiGraphicsExtractor, int mouseX, int mouseY, float partialTicks){
        GuiGraphicsExtractor.blit(
                //#if MC >= 12106
                RenderPipelines.GUI_TEXTURED,
                //#elseif MC >= 12102
                //$$ RenderType::guiTextured,
                //#endif
                ((ButtonBuilder) builder).sprite, getX(), getY(), 0F, 0F, ((ButtonBuilder) builder).textureWidth, ((ButtonBuilder) builder).textureHeight, getWidth(), getHeight());
        if(!builder.getTitle().getString().isEmpty() && isHovered()){
            //#if MC <= 12105
            //$$ GuiGraphicsExtractor.renderTooltip(AlinLib.MINECRAFT.font, builder.getTitle(), mouseX, mouseY);
            //#else
            GuiGraphicsExtractor.setTooltipForNextFrame(AlinLib.MINECRAFT.font, builder.getTitle(), mouseX, mouseY);
            //#endif
        }
    }

    public void renderText(GuiGraphicsExtractor GuiGraphicsExtractor, int mouseX, int mouseY, float partialTicks){
        if(((ButtonBuilder) builder).sprite == null) {
            if (((ButtonBuilder) builder).rightTitle == null) {
                if (GuiUtils.isDoesNotFit(getMessage(), getWidthComponent(), getHeight()))
                    TextBox.renderScrollingString(GuiGraphicsExtractor, AlinLib.MINECRAFT.font, getMessage(), getXComponent() + (getHeight() - 8) / 2, getY(), getRight()- (getHeight() - 8) / 2, getBottom(), builder.getStyle().getTextColor(active), builder.getStyle().textShadow());
                else if (((ButtonBuilder) builder).getCentered())
                    GuiUtils.drawCenteredString(GuiGraphicsExtractor, AlinLib.MINECRAFT.font, builder.getTitle(), getXComponent() + getWidthComponent() / 2, getY() + (getHeight() - 8) / 2, builder.getStyle().getTextColor(active), builder.getStyle().textShadow());
                else
                    GuiGraphicsExtractor.text(AlinLib.MINECRAFT.font, builder.getTitle(), getXComponent() + (getHeight() - 8) / 2, getY() + (getHeight() - 8) / 2, builder.getStyle().getTextColor(active), builder.getStyle().textShadow());
            } else {
                if (GuiUtils.isDoesNotFit(Component.empty().append(builder.getTitle()).append(" ").append(((ButtonBuilder) builder).getRightTitle()), getWidthComponent(), getHeight())) {
                    this.setMessage(Component.empty().append(builder.getTitle()).append(" ").append(((ButtonBuilder) builder).rightTitle));
                    this.renderScrollingString(GuiGraphicsExtractor, AlinLib.MINECRAFT.font, 2, builder.getStyle().getTextColor(active), builder.getStyle().textShadow());
                } else {
                    GuiGraphicsExtractor.text(AlinLib.MINECRAFT.font, builder.getTitle(), getXComponent() + (getHeight() - 8) / 2, getY() + (getHeight() - 8) / 2, builder.getStyle().getTextColor(active), builder.getStyle().textShadow());
                    GuiGraphicsExtractor.text(AlinLib.MINECRAFT.font, ((ButtonBuilder) builder).getRightTitle(), getX() + getWidth() - AlinLib.MINECRAFT.font.width(((ButtonBuilder) builder).getRightTitle().getString()) - ((getHeight() - 8) / 2), getY() + (getHeight() - 8) / 2, builder.getStyle().getTextColor(active), builder.getStyle().textShadow());
                }
            }
            if (((ButtonBuilder) builder).icon != null)
                GuiGraphicsExtractor.blit(
                        //#if MC >= 12106
                        RenderPipelines.GUI_TEXTURED,
                        //#elseif MC >= 12102
                        //$$ RenderType::guiTextured,
                        //#endif
                        ((ButtonBuilder) builder).icon, getX(), getY(), 0.0f, 0.0f, getHeight(), getHeight(), getHeight(), getHeight());
        } else renderSprite(GuiGraphicsExtractor, mouseX, mouseY, partialTicks);
    }

    public void renderScrollingString(GuiGraphicsExtractor GuiGraphicsExtractor, Font font, int i, int j, boolean shadow) {
        int k = this.getX() + i;
        if (((ButtonBuilder) builder).icon != null) k+=getHeight();
        int l = this.getX() + this.getWidth() - i;
        TextBox.renderScrollingString(GuiGraphicsExtractor, font, this.getMessage(), k, this.getY(), l, this.getY() + this.getHeight(), j, shadow);
    }
    // Мелочи V2
    protected int getWidthComponent(){
        int widthC = (isResetable() ? getWidth()-getHeight()-2 : getWidth());
        if(builder instanceof ButtonBuilder) {
            if(((ButtonBuilder) builder).icon != null) widthC-= getHeight() + (getHeight() - 8) / 2;
        }
        return  widthC;
    }
    protected int getXComponent(){
        int xC = isResetable() ? getX()+getHeight()+2 : getX();
        if(builder instanceof  ButtonBuilder){
            if(((ButtonBuilder) builder).icon != null) xC+=getHeight() + (getHeight() - 8) / 2;
        }
        return xC;
    }
    protected boolean isResetable(){
        return this instanceof Resetable && ((Resetable) this).resettable() && AlinLib.bariumConfig.getBoolean("BUTTON.ENABLE_RESET_BUTTON", true);
    }

    @Override
    public void onClick(
    //#if MC < 12109
    //$$ double d, double e
    //#else
    MouseButtonEvent mouseButtonEvent, boolean bl
    //#endif
    ) {

        //#if MC >= 12109
        double d = mouseButtonEvent.x();
        //#endif
        if(isResetable() && (getX() < d && d < getX()+getHeight())) ((Resetable) this).resetValue();
        else super.onClick(
                //#if MC < 12109
                //$$ d, e
                //#else
                mouseButtonEvent, bl
                //#endif
        );
    }

    public boolean isHoveredOrFocused(boolean isReset, int mouseX, int mouseY) {
        int x = isReset ? getX() : getX()+22;
        int width = isReset ? 20 : getWidth()-22;
        boolean isHovered = mouseX >= x && mouseY >= this.getY() && mouseX < x + width && mouseY < this.getY() + this.height;
        return isHovered || (!isReset && isFocused());
    }
    @Override
    public boolean keyPressed(
            //#if MC < 12109
            //$$ int i, int j, int k
            //#else
            KeyEvent keyEvent
            //#endif
    ) {
        //#if MC >= 12109
        int i = keyEvent.key();
        //#endif
        if(i == InputConstants.KEY_DELETE && (this instanceof Resetable)) {
            ((Resetable) this).resetValue();
            assert AlinLib.MINECRAFT != null;
            new ToastBuilder()
                    .setTitle(builder.getTitle())
                    .setMessage(Component.translatable("alinlib.component.value_reset.toast"))
                    .setIcon(RESET)
                    .setIsWhiteIcon(true)
                    .buildAndShow();
            AlinLib.LOG.log(Component.translatable("alinlib.component.reset.toast"));
            return true;
        }
        return super.keyPressed(
                //#if MC < 12109
                //$$ i, j, k
                //#else
                keyEvent
                //#endif
                );
    }

    // Мелочи
    @Override
    public void onPress(
            //#if MC >= 12109
            InputWithModifiers inputWithModifiers
            //#endif
            ) {
        if(((ButtonBuilder) builder).getOnPress() != null) {
            ((ButtonBuilder) builder).getOnPress().onPress(this);
            setFocused(false);
        }
    }
    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        this.defaultButtonNarrationText(narrationElementOutput);
    }

    public interface OnPress {
        void onPress(Button button);
    }

    public Button setDescription(Component description){
        this.builder.setDescription(description);
        return this;
    }
    public Component getDescription(){
        return this.builder.getDescription();
    }
}
