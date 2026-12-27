package patches.adthtv

import app.morphe.patcher.fingerprint
import com.android.tools.smali.dexlib2.Opcode

// Matches the method that formats "Player: IjkMediaPlayer" and calls Settings.getPlayer()
internal val playerHudInfoFingerprint = fingerprint {
    strings(
        "Player: AndroidMediaPlayer",
        "Player: IjkMediaPlayer",
        "Player: IjkExoMediaPlayer",
    )
}

// Fallback: Matches Settings.getPlayer() directly by its bytecode pattern:
// calls SharedPreferences.getString(String, String) -> Integer.parseInt(String) -> returns I
internal val settingsGetPlayerFingerprint = fingerprint {
    returns("I")
    parameters()
    opcodes(
        Opcode.INVOKE_VIRTUAL,    // context.getString(R.string.pref_key_player)
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_INTERFACE,  // sharedPreferences.getString(key, "0")
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_STATIC,     // Integer.parseInt(str)
        Opcode.MOVE_RESULT,
        Opcode.RETURN,
    )
}
