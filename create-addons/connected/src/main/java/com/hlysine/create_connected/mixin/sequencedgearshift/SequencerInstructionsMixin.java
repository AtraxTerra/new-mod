package com.hlysine.create_connected.mixin.sequencedgearshift;

import com.hlysine.create_connected.registries.CCSequencerInstructions;
import com.zurrtum.create.content.kinetics.transmission.sequencer.SequencerInstructions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

/**
 * Adds the instructions of {@link CCSequencerInstructions}.
 */
@Mixin(value = SequencerInstructions.class, remap = false)
public class SequencerInstructionsMixin {

    @Invoker("<init>")
    private static SequencerInstructions create_connected$create(String name, int ordinal) {
        throw new AssertionError();
    }

    @Inject(method = "$values", at = @At("RETURN"), cancellable = true)
    private static void addInstructions(CallbackInfoReturnable<SequencerInstructions[]> cir) {
        SequencerInstructions[] values = cir.getReturnValue();
        String[] names = {"TURN_AWAIT", "TURN_TIME", "LOOP"};
        SequencerInstructions[] extended = Arrays.copyOf(values, values.length + names.length);
        for (int i = 0; i < names.length; i++)
            extended[values.length + i] = create_connected$create(names[i], values.length + i);
        cir.setReturnValue(extended);
    }

    @Inject(method = "needsPropagation", at = @At("HEAD"), cancellable = true)
    private void needsPropagation(CallbackInfoReturnable<Boolean> cir) {
        String name = ((SequencerInstructions) (Object) this).name();
        if (name.equals("TURN_AWAIT") || name.equals("TURN_TIME"))
            cir.setReturnValue(true);
    }
}
