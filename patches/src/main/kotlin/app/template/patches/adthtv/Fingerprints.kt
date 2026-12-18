package app.template.patches.adthtv

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal val handleBufferFingerprint = Fingerprint(
    returnType = "Z",
    filters = listOf(
        literal(200000L),
        opcode(Opcode.IGET_OBJECT),
        opcode(Opcode.NEW_INSTANCE),
        opcode(Opcode.INVOKE_DIRECT),
        opcode(Opcode.INVOKE_INTERFACE),
    ),
)
