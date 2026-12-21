package patches.adthtv

import app.morphe.patcher.fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal val setMediaItemsFingerprint = fingerprint {
    accessFlags(AccessFlags.PUBLIC)
    returns("V")
    parameters("Ljava/util/List;", "Z")
    custom { method, classDef ->
        method.name == "setMediaItems" &&
            classDef.type == "Lcom/google/android/exoplayer2/ExoPlayerImpl;"
    }
}
