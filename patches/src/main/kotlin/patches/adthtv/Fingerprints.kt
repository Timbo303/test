package patches.adthtv

import app.morphe.patcher.fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val createPlayerMethodFingerprint = fingerprint {
    custom { method, _ ->
        val insns = method.implementation?.instructions ?: return@custom false
        insns.any { insn ->
            insn.opcode == Opcode.NEW_INSTANCE &&
                (((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type?.let {
                    it.contains("IjkMediaPlayer") || it.contains("AndroidMediaPlayer")
                } == true)
        }
    }
}
