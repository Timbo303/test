package app.template.patches.adthtv

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

val COMPATIBILITY_ADTH_TV = Compatibility(
    name = "ADTH TV",
    packageName = "com.adth.tv_viewer",
)

val ignoreAudioDiscontinuityPatch = bytecodePatch(
    name = "Ignore audio timestamp discontinuity",
    description = "Resyncs the ExoPlayer audio clock on ATSC 3.0 timestamp jumps instead of firing a fatal AudioSink error.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ADTH_TV)

    execute {
        val handleBufferFingerprint = Fingerprint(
            returnType = "Z",
            filters = listOf(
                literal(200000L),
                opcode(Opcode.IGET_OBJECT),
                opcode(Opcode.NEW_INSTANCE),
                opcode(Opcode.INVOKE_DIRECT),
                opcode(Opcode.INVOKE_INTERFACE),
            ),
        )

        val method = handleBufferFingerprint.method

        val listenerFieldIndex = method.instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.IGET_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference?.let { ref ->
                    ref is FieldReference &&
                        ref.definingClass == "Lcom/google/android/exoplayer2/audio/DefaultAudioSink;" &&
                        ref.name == "listener"
                } == true
        }

        if (listenerFieldIndex == -1) {
            throw IllegalStateException("Could not locate DefaultAudioSink.listener instruction")
        }

        // Removes:
        // 0: iget-object v5, v1, DefaultAudioSink;->listener
        // 1: new-instance v13, AudioSink$UnexpectedDiscontinuityException
        // 2: invoke-direct v13, ..., <init>(JJ)V
        // 3: invoke-interface v5, v13, onAudioSinkError(Ljava/lang/Exception;)V
        method.removeInstructions(listenerFieldIndex, 4)
    }
}
