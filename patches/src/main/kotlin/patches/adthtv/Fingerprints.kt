package patches.adthtv

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal val setMediaItemsFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "Z"),
    custom = { method, classDef ->
        method.name == "setMediaItems" &&
            (classDef.type.contains("ExoPlayer") || classDef.superclass?.contains("BasePlayer") == true)
    }
)
