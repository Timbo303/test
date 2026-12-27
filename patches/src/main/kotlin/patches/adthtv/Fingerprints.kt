package patches.adthtv

import app.morphe.patcher.fingerprint

internal val getPlayerTypeFingerprint = fingerprint {
    returns("I") // Returns the integer player constant (1, 2, or 3)
    strings("pref.player")
}
