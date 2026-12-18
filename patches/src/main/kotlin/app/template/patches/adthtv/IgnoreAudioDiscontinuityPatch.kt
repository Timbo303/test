package app.template.patches.adthtv

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val ignoreAudioDiscontinuityPatch = bytecodePatch(
    name = "Ignore audio timestamp discontinuity",
    description = "Resyncs the ExoPlayer audio clock on ATSC 3.0 timestamp jumps instead of firing a fatal AudioSink error.",
    default = true,
) {
    compatibleWith(
        packageName = "com.tolka.airialtv_atsc_launcher",
        name = "ADTH TV",
        description = "ADTH NextGen TV Launcher",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000,
        signatures = emptySet(),
        targets = listOf(
            AppTarget(version = null),
        ),
        formFactor = FormFactor.TV,
    )

    execute {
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
