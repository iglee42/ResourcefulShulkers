package fr.iglee42.resourcefulshulkers.client.screen;

import fr.iglee42.resourcefulshulkers.RSIds;
import fr.iglee42.resourcefulshulkers.blocks.entites.GeneratingBoxBlockEntity;
import fr.iglee42.resourcefulshulkers.client.screen.widgets.ChooseItemButton;
import fr.iglee42.resourcefulshulkers.config.RSServerConfig;
import fr.iglee42.resourcefulshulkers.menu.GeneratingBoxMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

public class GeneratingBoxScreen extends AbstractContainerScreen<GeneratingBoxMenu> {
    private static final ResourceLocation TEXTURE =
            RSIds.id("textures/gui/generating_box.png");

    public GeneratingBoxScreen(GeneratingBoxMenu menu, Inventory inventory, Component component) {
        super(menu, inventory, component);
    }

    @Override
    protected void init() {
        super.init();
        if (menu.getBlockEntity().availableItems().size() > 1)
            addRenderableWidget(ChooseItemButton.forGeneratingBox(
                    getGuiLeft() + imageWidth - 23, getGuiTop() + 36, menu.getBlockEntity()));
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float p_97788_, int p_97789_, int p_97790_) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        graphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics p_281635_, int p_282681_, int p_283686_) {}

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        renderBackground(graphics, mouseX, mouseY, delta);
        super.render(graphics, mouseX, mouseY, delta);

        int progress = menu.getBlockEntity().getProgress();
        graphics.blit(TEXTURE,x + 35,y +37,0,166, (int) ((progress / (float) RSServerConfig.BOX_MAX_PROGRESS.get()) * 100),8);

        renderTooltip(graphics, mouseX, mouseY);


        boolean isInvalid = menu.getBlockEntity().currentItem().isEmpty() || menu.getBlockEntity().isAccelerated();
        int maxX = x + imageWidth - 7 - (menu.getBlockEntity().availableItems().size() > 1 ? 18 : 0);
        graphics.fill(x, y, x+1, y+1, 0xFFFFFFFF);
        Component generatingText = getGeneratingText(menu.getBlockEntity().currentItem(), menu.getBlockEntity().isAccelerated());
        drawScrollingString(graphics, font, generatingText, x + 7, maxX, y+40, !isInvalid ? 4210752: ChatFormatting.RED.getColor());

        int durability = menu.getBlockEntity().getDurability();
        float durabilityProgress = Math.max(0,durability / (float) RSServerConfig.getMaxDurability());
        Component durabilityText = durability > 0 ?
                Component.translatable(
                        "gui.resourcefulshulkers.durability",
                        Component.literal(String.valueOf(durability)).withStyle(style->style.withColor(Mth.hsvToRgb(durabilityProgress / 3.0F, 0.9F, 0.9F))),
                        RSServerConfig.getMaxDurability())
                : Component.translatable("gui.resourcefulshulkers.reload").withStyle(ChatFormatting.RED);
        drawCenteredString(graphics,font, durabilityText,x + imageWidth / 2, y+5,4210752);

        String addedDurabilityText = "+"+menu.getBlockEntity().getAddedDurability();
        graphics.drawString(font,addedDurabilityText , x+150 - font.width(addedDurabilityText) ,y + 58 , 4210752,false);
    }

    public void drawCenteredString(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x - font.width(text) / 2, y, color,false);
    }

    private Component getGeneratingText(ItemStack stack, boolean isAccelerated){
        if (stack.isEmpty()) return Component.translatable("gui.resourcefulshulkers.resource_not_found");
        if (isAccelerated) return Component.translatable("gui.resourcefulshulkers.no_acceleration");
        return Component.translatable("gui.resourcefulshulkers.generating", Component.translatable(stack.getDescriptionId()));
    }
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int drawScrollingString(GuiGraphics graphics, Font font, Component text, int minX, int maxX, int y, int color) {
        int maxWidth = maxX - minX;
        int textWidth = font.width(text.getVisualOrderText());
        if (textWidth <= maxWidth) {
            return graphics.drawString(font, text, minX, y, color,false);
        } else {
            Objects.requireNonNull(font);
            renderScrollingString(graphics, font, text, minX, y, maxX, y + 9, color);
            return maxWidth;
        }
    }

    public static void renderScrollingString(
            GuiGraphics guiGraphics,
            Font font,
            Component component,
            int x,
            int y,
            int maxWidth,
            int height,
            int color
    ) {
        renderScrollingString(
                guiGraphics,
                font,
                component,
                (x + maxWidth) / 2,
                x,
                y,
                maxWidth,
                height,
                color
        );
    }

    public static void renderScrollingString(
            GuiGraphics guiGraphics,
            Font font,
            Component component,
            int centerX,
            int minX,
            int minY,
            int maxX,
            int maxY,
            int color
    ) {
        int textWidth = font.width(component);
        int textY = (minY + maxY - 9) / 2 + 1;
        int availableWidth = maxX - minX;

        if (textWidth > availableWidth) {
            int overflowWidth = textWidth - availableWidth;

            double elapsedTime = Util.getMillis() / 1000.0;
            double scrollDuration = Math.max(overflowWidth * 0.5, 3.0);

            double scrollProgress =
                    Math.sin(
                            (Math.PI / 2.0) *
                                    Math.cos((Math.PI * 2.0) * elapsedTime / scrollDuration)
                    ) / 2.0 + 0.5;

            double scrollOffset = Mth.lerp(
                    scrollProgress,
                    0.0,
                    overflowWidth
            );

            guiGraphics.enableScissor(minX, minY, maxX, maxY);

            guiGraphics.drawString(
                    font,
                    component,
                    minX - (int) scrollOffset,
                    textY,
                    color,
                    false
            );

            guiGraphics.disableScissor();
        } else {
            int textX = Mth.clamp(
                    centerX,
                    minX + textWidth / 2,
                    maxX - textWidth / 2
            );

            guiGraphics.drawString(
                    font,
                    component,
                    textX - textWidth / 2,
                    textY,
                    color,
                    false
            );
        }
    }
}
