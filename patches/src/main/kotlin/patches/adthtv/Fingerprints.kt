package patches.adthtv

import app.morphe.patcher.fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val createPlayerMethodFingerprint = fingerprint {
    parameters("I")
    custom { method, _ ->
        val instructions = method.implementation?.instructions ?: return@custom false
        var hasSwitch = false
        var createsPlayer = false

        for (insn in instructions) {
            if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
                hasSwitch = true
            }
            if (insn.opcode == Opcode.NEW_INSTANCE) {
                val type = ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type ?: ""
                if (type.contains("IjkMediaPlayer") || type.contains("AndroidMediaPlayer") || type.contains("IjkExoMediaPlayer")) {
                    createsPlayer = true
                }
            }
        }
        hasSwitch && createsPlayer
    }
}
