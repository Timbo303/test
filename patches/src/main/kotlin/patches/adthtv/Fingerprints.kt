package patches.adthtv

import app.morphe.patcher.fingerprint
import com.android.tools.smali.dexlib2.Opcode

internal val createPlayerFingerprint = fingerprint {
    returns("Ltv/danmaku/ijk/media/player/IMediaPlayer;")
    parameters("I")
    opcodes(
        Opcode.PACKED_SWITCH, // switch (playerType)
    )
    custom { method, classDef ->
        classDef.type.endsWith("IjkVideoView;") || method.name == "createPlayer"
    }
}
