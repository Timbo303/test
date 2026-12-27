package patches.adthtv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption

@Suppress("unused")
val forcePlayerEnginePatch = bytecodePatch(
    name = "Force built-in player engine",
    description = "Forces ADTH TV to use a specific built-in player backend (AndroidMediaPlayer, IjkMediaPlayer, or IjkExoMediaPlayer).",
) {
    compatibleWith("com.adth.tv_viewer")

    val playerEngine by stringOption(
        key = "playerEngine",
        default = "2",
        values = mapOf(
            "AndroidMediaPlayer" to "1",
            "IjkMediaPlayer" to "2",
            "IjkExoMediaPlayer" to "3",
        ),
        title = "Player Engine",
        description = "Select which built-in player backend to force.",
        required = true,
    )

    execute {
        val engineId = playerEngine!!.toInt()

        getPlayerTypeFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x$engineId
                return v0
            """.trimIndent()
        )
    }
}
