package patches.adthtv

import app.morphe.patcher.fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal val launchExternalPlayerFingerprint = fingerprint {
    accessFlags(AccessFlags.PUBLIC)
    returns("V")
    // Match the string or method call used right before ExoPlayer starts playback.
    // Open com.adth.tv_viewer in JADX, search for "setMediaItem" or "fromUri",
    // and replace the parameters/strings below with the enclosing method's details.
    parameters("Ljava/util/List;")
    strings("http://127.0.0.1") // ADTH's local tuner HTTP server prefix, if applicable
}
