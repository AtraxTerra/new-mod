package com.hlysine.create_connected.client.gui;

import com.hlysine.create_connected.ConnectedLang;
import com.hlysine.create_connected.content.sequencedpulsegenerator.ConfigureSequencedPulseGeneratorPacket;
import com.hlysine.create_connected.content.sequencedpulsegenerator.SequencedPulseGeneratorBlockEntity;
import com.hlysine.create_connected.content.sequencedpulsegenerator.instructions.EndInstruction;
import com.hlysine.create_connected.content.sequencedpulsegenerator.instructions.Instruction;
import com.hlysine.create_connected.registries.CCBlocks;
import com.hlysine.create_connected.registries.CCGuiTextures;
import com.zurrtum.create.client.catnip.gui.AbstractSimiScreen;
import com.zurrtum.create.client.catnip.gui.element.GuiGameElement;
import com.zurrtum.create.client.catnip.gui.element.GuiGameElement.GuiItemRenderBuilder;
import com.zurrtum.create.client.catnip.gui.widget.ElementWidget;
import com.zurrtum.create.client.foundation.gui.AllIcons;
import com.zurrtum.create.client.foundation.gui.widget.IconButton;
import com.zurrtum.create.client.foundation.gui.widget.ScrollInput;
import com.zurrtum.create.client.foundation.gui.widget.SelectionScrollInput;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.Vector;
import java.util.function.Function;

import static com.hlysine.create_connected.content.sequencedpulsegenerator.SequencedPulseGeneratorBlockEntity.INSTRUCTION_CAPACITY;

public class SequencedPulseGeneratorScreen extends AbstractSimiScreen {

    private final CCGuiTextures background = CCGuiTextures.SEQUENCER;
    private final SequencedPulseGeneratorBlockEntity be;
    private GuiItemRenderBuilder renderedItem;

    private final ListTag compareTag;
    private final Vector<Instruction> instructions;

    private Vector<Vector<ScrollInput>> inputs;

    public SequencedPulseGeneratorScreen(SequencedPulseGeneratorBlockEntity be) {
        super(ConnectedLang.translateDirect("gui.sequenced_pulse_generator.title"));
        this.instructions = be.getInstructions();
        this.be = be;
        compareTag = Instruction.serializeAll(instructions);
    }

    @Override
    protected void init() {
        renderedItem = GuiGameElement.of(CCBlocks.SEQUENCED_PULSE_GENERATOR.asStack()).scale(5);

        setWindowSize(background.width, background.height);
        setWindowOffset(-20, 0);
        super.init();

        int x = guiLeft;
        int y = guiTop;

        inputs = new Vector<>(INSTRUCTION_CAPACITY);
        for (int row = 0; row < INSTRUCTION_CAPACITY; row++)
            inputs.add(new Vector<>(3));

        for (int row = 0; row < instructions.size(); row++)
            initInputsOfRow(row, x, y);

        IconButton confirmButton = new IconButton(x + background.width - 33, y + background.height - 24, AllIcons.I_CONFIRM);
        confirmButton.withCallback(this::onClose);
        addRenderableWidget(confirmButton);
        addRenderableWidget(new ElementWidget(x + background.width + 6, y + background.height - 56).showingElement(renderedItem));
    }

    private void initInputsOfRow(int row, int backgroundX, int backgroundY) {
        int x = backgroundX + 30;
        int y = backgroundY + 20;
        int rowHeight = 22;

        Vector<ScrollInput> rowInputs = inputs.get(row);
        removeWidgets(rowInputs);
        rowInputs.clear();
        Instruction instruction = instructions.get(row);

        ScrollInput type =
                new SelectionScrollInput(x, y + rowHeight * row, 138, 18)
                        .forOptions(Instruction.getOptions())
                        .calling(state -> instructionUpdated(row, state))
                        .setState(instruction.getOrdinal())
                        .titled(ConnectedLang.translateDirect("gui.sequenced_pulse_generator.instruction"));
        ScrollInput value =
                new ScrollInput(x + 140, y + rowHeight * row, 28, 18)
                        .calling(state -> instructions.get(row).setParam(state));
        ScrollInput signal =
                new ScrollInput(x + 170, y + rowHeight * row, 28, 18)
                        .withRange(0, 16)
                        .setState(instruction.getSignal())
                        .calling(state -> instructions.get(row).setSignal(state));

        rowInputs.add(type);
        rowInputs.add(value);
        rowInputs.add(signal);

        addRenderableWidgets(rowInputs);
        updateParamsOfRow(row);
    }

    private void updateParamsOfRow(int row) {
        Instruction instruction = instructions.get(row);
        Vector<ScrollInput> rowInputs = inputs.get(row);
        Instruction.ParameterConfig config = instruction.paramConfig;

        ScrollInput param = rowInputs.get(1);
        param.active = param.visible = config != null;
        if (config != null) {
            param.withRange(config.minValue(), config.maxValue() + 1)
                    .titled(ConnectedLang.translateDirect(instruction.getParamLangKey()))
                    .withShiftStep(config.shiftStepValue())
                    .setState(instruction.getParam())
                    .onChanged();
            Instruction.StepFunction step = config.stepFunction();
            if (step != null)
                param.withStepFunction(context -> step.getStep(context.currentValue, context.forward, context.shift));
            else
                param.withStepFunction(param.standardStep());
        }

        ScrollInput signal = rowInputs.get(2);
        signal.active = signal.visible = instruction.hasSignal;
        if (instruction.hasSignal) {
            signal.titled(ConnectedLang.translateDirect(instruction.getSignalLangKey()))
                    .setState(instruction.getSignal())
                    .onChanged();
        }
    }

    @Override
    protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        int x = guiLeft;
        int y = guiTop;

        render(graphics, background, x, y);

        for (int row = 0; row < INSTRUCTION_CAPACITY; row++) {
            int yOffset = CCGuiTextures.SEQUENCER_EMPTY.height * row;
            render(graphics, CCGuiTextures.SEQUENCER_EMPTY, x, y + 16 + yOffset);
            if (row >= instructions.size())
                continue;

            Instruction instruction = instructions.get(row);
            render(graphics, instruction.getBackground(), x, y + 16 + yOffset);

            label(graphics, 36, yOffset - 1, ConnectedLang.translateDirect(instruction.getLangKey()));
            if (instruction.paramConfig != null) {
                Function<Integer, Component> formatter = instruction.paramConfig.formatter();
                Component text = formatter == null ? Component.literal(String.valueOf(instruction.getParam())) : formatter.apply(instruction.getParam());
                label(graphics, 172 + (12 - font.width(text) / 2), yOffset - 1, text);
            }
            if (instruction.hasSignal)
                label(graphics, 209, yOffset - 1, Component.literal(String.valueOf(instruction.getSignal())));
        }

        graphics.text(font, title, x + (background.width - 8) / 2 - font.width(title) / 2, y + 4, 0xFF592424, false);
    }

    private static void render(GuiGraphicsExtractor graphics, CCGuiTextures texture, int x, int y) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture.location, x, y, texture.startX, texture.startY, texture.width, texture.height, 256, 256);
    }

    private void label(GuiGraphicsExtractor graphics, int x, int y, Component text) {
        graphics.text(font, text, guiLeft + x, guiTop + 26 + y, 0xFFFFFFEE, true);
    }

    @Override
    public void removed() {
        renderedItem.clear();
        ListTag serialized = Instruction.serializeAll(instructions);
        if (!serialized.equals(compareTag))
            ClientPacketDistributor.sendToServer(new ConfigureSequencedPulseGeneratorPacket(be.getBlockPos(), serialized));
    }

    private void instructionUpdated(int index, int state) {
        Instruction newValue = Instruction.getByOrdinal(state);
        instructions.set(index, newValue);
        updateParamsOfRow(index);
        if (newValue.terminal) {
            for (int i = instructions.size() - 1; i > index; i--) {
                instructions.remove(i);
                Vector<ScrollInput> rowInputs = inputs.get(i);
                removeWidgets(rowInputs);
                rowInputs.clear();
            }
        } else {
            if (index + 1 < INSTRUCTION_CAPACITY && index + 1 == instructions.size()) {
                instructions.add(new EndInstruction());
                initInputsOfRow(index + 1, guiLeft, guiTop);
            }
        }
    }

}
