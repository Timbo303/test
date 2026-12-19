package patches.adthtv

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import patches.adthtv.COMPAT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

val increaseAudioDiscontinuityThresholdPatch = bytecodePatch(
    name = "Increase audio discontinuity threshold",
    description = "Raises ExoPlayer's audio timestamp discontinuity limit from 200ms to 10 seconds to prevent ATSC 3.0 playback freezes.",
    default = true,
) {
    compatibleWith(COMPAT)

    execute {
        val method = handleBufferFingerprint.method

        val thresholdIndex = method.instructions.indexOfFirst { instruction ->
            (instruction.opcode == Opcode.CONST_WIDE_32 || instruction.opcode == Opcode.CONST_WIDE) &&
                (instruction as? WideLiteralInstruction)?.wideLiteral == 200000L
        }

        if (thresholdIndex == -1) {
            throw IllegalStateException("Could not locate 200000L (0x30d40) discontinuity threshold instruction")
        }

        val register = (method.instructions[thresholdIndex] as OneRegisterInstruction).registerA

        // Replaces `const-wide/32 vX, 0x30d40` (200ms) with `const-wide/32 vX, 0x989680` (10 seconds)
        method.replaceInstruction(
            thresholdIndex,
            "const-wide/32 v$register, 0x989680",
        )
    }
}
