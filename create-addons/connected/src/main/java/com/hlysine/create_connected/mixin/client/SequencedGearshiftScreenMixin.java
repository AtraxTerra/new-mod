package com.hlysine.create_connected.mixin.client;

import com.hlysine.create_connected.registries.CCSequencerInstructions;
import com.zurrtum.create.client.catnip.gui.AbstractSimiScreen;
import com.zurrtum.create.client.content.kinetics.transmission.sequencer.SequencedGearshiftScreen;
import com.zurrtum.create.client.foundation.gui.AllGuiTextures;
import com.zurrtum.create.client.foundation.gui.widget.ScrollInput;
import com.zurrtum.create.content.kinetics.transmission.sequencer.Instruction;
import com.zurrtum.create.content.kinetics.transmission.sequencer.SequencerInstructions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Vector;

/**
 * What the screen shows for the instructions of {@link CCSequencerInstructions}.
 */
@Mixin(value = SequencedGearshiftScreen.class, remap = false)
public abstract class SequencedGearshiftScreenMixin extends AbstractSimiScreen {
    @Shadow
    @Final
    private Vector<Instruction> instructions;
    @Shadow
    private Vector<Vector<ScrollInput>> inputs;

    @Inject(method = "hasValueParameter", at = @At("HEAD"), cancellable = true)
    private static void hasValueParameter(SequencerInstructions def, CallbackInfoReturnable<Boolean> cir) {
        if (def == CCSequencerInstructions.TURN_TIME)
            cir.setReturnValue(true);
    }

    @Inject(method = "hasSpeedParameter", at = @At("HEAD"), cancellable = true)
    private static void hasSpeedParameter(SequencerInstructions def, CallbackInfoReturnable<Boolean> cir) {
        if (def == CCSequencerInstructions.TURN_TIME || def == CCSequencerInstructions.TURN_AWAIT)
            cir.setReturnValue(true);
    }

    @Inject(method = "maxValue", at = @At("HEAD"), cancellable = true)
    private static void maxValue(SequencerInstructions def, CallbackInfoReturnable<Integer> cir) {
        if (def == CCSequencerInstructions.TURN_TIME)
            cir.setReturnValue(600);
    }

    @Inject(method = "shiftStep", at = @At("HEAD"), cancellable = true)
    private static void shiftStep(SequencerInstructions def, CallbackInfoReturnable<Integer> cir) {
        if (def == CCSequencerInstructions.TURN_TIME)
            cir.setReturnValue(20);
    }

    @Inject(method = "defaultValue", at = @At("HEAD"), cancellable = true)
    private static void defaultValue(SequencerInstructions def, CallbackInfoReturnable<Integer> cir) {
        if (def == CCSequencerInstructions.TURN_TIME)
            cir.setReturnValue(10);
    }

    @Inject(method = "parameterKey", at = @At("HEAD"), cancellable = true)
    private static void parameterKey(SequencerInstructions def, CallbackInfoReturnable<String> cir) {
        if (def == CCSequencerInstructions.TURN_TIME)
            cir.setReturnValue("gui.sequenced_gearshift.instruction.turn_time.duration");
    }

    /**
     * Fails for an instruction it doesn't know.
     */
    @Inject(method = "background", at = @At("HEAD"), cancellable = true)
    private static void background(SequencerInstructions def, CallbackInfoReturnable<AllGuiTextures> cir) {
        if (def == CCSequencerInstructions.TURN_TIME || def == CCSequencerInstructions.TURN_AWAIT)
            cir.setReturnValue(AllGuiTextures.SEQUENCER_INSTRUCTION);
        else if (def == CCSequencerInstructions.LOOP)
            cir.setReturnValue(AllGuiTextures.SEQUENCER_END);
    }

    @Inject(method = "formatValue", at = @At("HEAD"), cancellable = true)
    private static void formatValue(SequencerInstructions def, int value, CallbackInfoReturnable<String> cir) {
        if (def == CCSequencerInstructions.TURN_TIME)
            cir.setReturnValue(value >= 20 ? value / 20 + "s" : value + "t");
    }

    @Inject(method = "updateParamsOfRow", at = @At("TAIL"))
    private void updateParamsOfRow(int row, CallbackInfo ci) {
        if (instructions.get(row).instruction != CCSequencerInstructions.TURN_TIME)
            return;
        inputs.get(row).get(1).withStepFunction(context -> {
            int v = context.currentValue;
            if (!context.forward)
                v--;
            if (v < 20)
                return context.shift ? 20 : 1;
            return context.shift ? 100 : 20;
        });
    }

    /**
     * Nothing follows a loop.
     */
    @Inject(method = "instructionUpdated", cancellable = true,
            at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/client/content/kinetics/transmission/sequencer/SequencedGearshiftScreen;updateParamsOfRow(I)V", shift = At.Shift.AFTER))
    private void handleLoop(int index, int state, CallbackInfo ci) {
        if (instructions.get(index).instruction != CCSequencerInstructions.LOOP)
            return;
        for (int i = instructions.size() - 1; i > index; i--) {
            instructions.remove(i);
            Vector<ScrollInput> rowInputs = inputs.get(i);
            removeWidgets(rowInputs);
            rowInputs.clear();
        }
        ci.cancel();
    }
}
