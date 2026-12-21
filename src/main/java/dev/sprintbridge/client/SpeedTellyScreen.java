package dev.sprintbridge.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public final class SpeedTellyScreen extends Screen {
    private static final FontDescription FONT = new FontDescription.Resource(Identifier.fromNamespaceAndPath("sprintbridge", "settings"));
    private static final FontDescription HEADING = new FontDescription.Resource(Identifier.fromNamespaceAndPath("sprintbridge", "heading"));
    private final Screen parent;
    private int left, top, panelWidth;
    private static final int PANEL_HEIGHT = 190;
    private EditBox turnAmountField;

    public SpeedTellyScreen(Screen parent) {
        super(Component.literal("Speed Telly settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(316, width - 8);
        left = (width - panelWidth) / 2;
        top = (height - PANEL_HEIGHT) / 2;
        int x = left + 12;
        int full = panelWidth - 24;
        int half = (full - 4) / 2;
        option(x, top + 51, half, () -> "Place turn: " + (SprintBridge.settings().turnRight() ? "Right" : "Left"),
                SprintBridge::toggleTurnDirection);
        option(x + half + 4, top + 51, half, () -> "Offsets: " + (SprintBridge.settings().centered() ? "Center" : "Side"), () -> minecraft.gui.setScreen(new OffsetScreen(this)));
        option(x, top + 74, full, () -> Component.translatable(SprintBridge.settings().changeBlocks()
                        ? "sprintbridge.blocks_changer.on" : "sprintbridge.blocks_changer.off").getString(), SprintBridge::toggleBlockStacks);
        option(x, top + 97, full, () -> Component.translatable(SprintBridge.missQueued()
                ? "sprintbridge.miss_queued" : "sprintbridge.queue_miss").getString(), SprintBridge::queueMiss);
        addTurnAmount(x, top + 121, full);
        int third = (full - 8) / 3;
        option(x, top + 159, third, () -> "Presets", () -> minecraft.gui.setScreen(new PresetScreen(this)));
        option(x + third + 4, top + 159, third, () -> "Credits", () -> minecraft.gui.setScreen(new ContributorScreen(this)));
        option(x + 2 * (third + 4), top + 159, full - 2 * (third + 4), () -> Component.translatable("gui.done").getString(), this::onClose);
    }

    private void addTurnAmount(int x, int y, int width) {
        int percent = SprintBridge.settings().turnWhilePlacing();
        TurnSlider slider = addRenderableWidget(new TurnSlider(x, y, width - 44, percent));
        turnAmountField = addRenderableWidget(new EditBox(font, x + width - 38, y, 38, 20,
                Component.literal("Extra last-block turn, 0 to 100 percent")) {
            @Override public void setFocused(boolean focused) {
                super.setFocused(focused);
                if (!focused) setValue(Integer.toString(SprintBridge.settings().turnWhilePlacing()));
            }
        });
        turnAmountField.setMaxLength(3);
        turnAmountField.setValue(Integer.toString(percent));
        turnAmountField.setResponder(s -> {
            if (!(s.isEmpty() || s.matches("[0-9]{1,3}") && Integer.parseInt(s) <= 100)) {
                // 26.2 EditBox has no input filter: reject invalid text by restoring the last valid value.
                turnAmountField.setValue(Integer.toString(SprintBridge.settings().turnWhilePlacing()));
                return;
            }
            if (!s.isEmpty()) slider.typeAmount(Integer.parseInt(s));
        });
    }

    private final class TurnSlider extends AbstractSliderButton {
        TurnSlider(int x, int y, int width, int percent) {
            super(x, y, width, 20, Component.empty(), percent / 100.0);
            updateMessage();
        }

        private int percent() { return (int)Math.round(value * 100); }
        void typeAmount(int percent) { setValue(percent / 100.0); }

        @Override protected void applyValue() {
            int percent = percent();
            SprintBridge.setPlacementTurnAmount(percent);
            String digits = Integer.toString(percent);
            if (turnAmountField != null && !digits.equals(turnAmountField.getValue())) turnAmountField.setValue(digits);
        }

        @Override protected void updateMessage() {
            setMessage(lettering("Extra last-block turn: " + percent() + "%"));
        }

        @Override public boolean keyPressed(KeyEvent input) {
            if (input.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT || input.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT) {
                typeAmount(Math.clamp(percent() + (input.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT ? 1 : -1), 0, 100));
                return true;
            }
            return super.keyPressed(input);
        }

        @Override public void extractWidgetRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY();
            drawLabel(ctx, lettering("Extra last-block turn"), x, y, 0xffeeeeee);
            int thumb = x + 4 + (int)Math.round((getWidth() - 8) * value);
            MenuArt.rounded(ctx, x + 3, y + 14, getWidth() - 6, 3, 1, 0xff52565b);
            ctx.fill(x + 3, y + 14, thumb, y + 17, 0xffc6c9cf);
            MenuArt.rounded(ctx, thumb - 4, y + 11, 8, 8, 4, isFocused() || isHovered() ? 0xffffffff : 0xffdddddd);
        }
    }

    private void option(int x, int y, int width, Supplier<String> label, Runnable change) {
        addRenderableWidget(new AbstractButton(x, y, width, 20, lettering(label.get())) {
            @Override public void onPress(InputWithModifiers input) {
                change.run();
                setMessage(lettering(label.get()));
            }

            @Override protected void extractContents(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
                if (!getMessage().getString().equals(label.get())) setMessage(lettering(label.get()));
                boolean highlight = isHovered() || isFocused();
                MenuArt.rounded(ctx, getX(), getY(), getWidth(), getHeight(), 4, highlight ? 0xffeeeeee : 0xff47494c);
                MenuArt.rounded(ctx, getX() + 1, getY() + 1, getWidth() - 2, getHeight() - 2, 3, highlight ? 0xff292a2d : 0xff191a1c);
                Component text = getMessage();
                SpeedTellyScreen.this.drawLabel(ctx, text, getX() + (getWidth() - labelWidth(text)) / 2, getY() + 6, 0xffeeeeee);
            }

            @Override protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput builder) {
                defaultButtonNarrationText(builder);
            }
        });
    }

    private static Component lettering(String value) {
        return Component.literal(value).withStyle(style -> style.withFont(FONT));
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        MenuArt.rounded(context, left, top, panelWidth, PANEL_HEIGHT, 9, 0xfff4f4f4);
        MenuArt.rounded(context, left + 1, top + 1, panelWidth - 2, PANEL_HEIGHT - 2, 8, 0xff080808);
        if (CreditArtwork.available()) CreditArtwork.drawHeading(context, width, top + 9);
        else context.centeredText(font, Component.literal("By DanielAtias").withStyle(s -> s.withFont(HEADING)), width / 2, top + 11, 0xffffffff);
        int statusY = top + 28;
        for (var line : font.split(lettering("Last opener: " + SprintBridge.lastOpener()), panelWidth - 20)) {
            context.text(font, line, (width - font.width(line)) / 2, statusY, 0xffdddddd, false);
            statusY += font.lineHeight;
        }
        centered(context, lettering("Last speed: " + SprintBridge.lastSpeed()), top + 146, 0xffdddddd);
        super.extractRenderState(context, mouseX, mouseY, delta);
    }

    private void centered(GuiGraphicsExtractor ctx, Component text, int y, int color) {
        drawLabel(ctx, text, (width - labelWidth(text)) / 2, y, color);
    }

    private int labelWidth(Component text) {
        int width = MenuArt.width(text.getString());
        return width < 0 ? font.width(text) : width;
    }

    private void drawLabel(GuiGraphicsExtractor ctx, Component text, int x, int y, int color) {
        if (!MenuArt.label(ctx, text.getString(), x, y, color)) ctx.text(font, text, x, y, color, false);
    }
}

