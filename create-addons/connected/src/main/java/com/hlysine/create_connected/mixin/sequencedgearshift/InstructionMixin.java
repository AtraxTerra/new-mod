package com.hlysine.create_connected.mixin.sequencedgearshift;

import com.hlysine.create_connected.registries.CCSequencerInstructions;
import com.zurrtum.create.content.kinetics.transmission.sequencer.Instruction;
import com.zurrtum.create.content.kinetics.transmission.sequencer.InstructionSpeedModifiers;
import com.zurrtum.create.content.kinetics.transmission.sequencer.OnIsPoweredResult;
import com.zurrtum.create.content.kinetics.transmission.sequencer.SequencerInstructions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * What the instructions of {@link CCSequencerInstructions} do. A loop is handled by the block entity.
 */
@Mixin(value = Instruction.class, remap = false)
public class InstructionMixin {

    @Shadow
    public SequencerInstructions instruction;
    @Shadow
    public InstructionSpeedModifiers speedModifier;
    @Shadow
    public int value;

    @Inject(method = "getDuration", at = @At("HEAD"), cancellable = true)
    private void getCustomDuration(float currentProgress, float speed, CallbackInfoReturnable<Integer> cir) {
        if (instruction == CCSequencerInstructions.TURN_AWAIT)
            cir.setReturnValue(-1);
        else if (instruction == CCSequencerInstructions.TURN_TIME)
            cir.setReturnValue((int) (value - currentProgress));
    }

    @Inject(method = "getTickProgress", at = @At("HEAD"), cancellable = true)
    private void getCustomTickProgress(float speed, CallbackInfoReturnable<Float> cir) {
        if (instruction == CCSequencerInstructions.TURN_TIME)
            cir.setReturnValue(1f);
    }

    @Inject(method = "getSpeedModifier", at = @At("HEAD"), cancellable = true)
    private void getCustomSpeedModifier(CallbackInfoReturnable<Integer> cir) {
        if (instruction == CCSequencerInstructions.TURN_AWAIT || instruction == CCSequencerInstructions.TURN_TIME)
            cir.setReturnValue(speedModifier.value);
    }

    @Inject(method = "onRedstonePulse", at = @At("HEAD"), cancellable = true)
    private void onCustomRedstonePulse(CallbackInfoReturnable<OnIsPoweredResult> cir) {
        if (instruction == CCSequencerInstructions.TURN_AWAIT)
            cir.setReturnValue(OnIsPoweredResult.CONTINUE);
    }
}
