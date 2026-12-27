package patches.adthtv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val forcePlayerEnginePatch = bytecodePatch(
    name = "Force built-in player engine",
    description = "Forces ADTH TV to use a specific built-in player backend (AndroidMediaPlayer, IjkMediaPlayer, or IjkExoMediaPlayer).",
) {
    compatibleWith(COMPAT)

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

        // Find the Settings.getPlayer() method called inside the method with "Player: IjkMediaPlayer"
        val hudMethod = playerHudInfoFingerprint.method
        val getPlayerRef = hudMethod.instructions
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .firstOrNull { it.returnType == "I" && it.parameterTypes.isEmpty() }
            ?: throw PatchException("Could not find getPlayer() call in HUD info method")

        val targetMethod = proxy(classes.first { it.type == getPlayerRef.definingClass })
            .mutableClass
            .methods
            .first { it.name == getPlayerRef.name && it.parameterTypes.isEmpty() && it.returnType == "I" }

        targetMethod.addInstructions(
            0,
            """
                const/4 v0, 0x$engineId
                return v0
            """.trimIndent()
        )
    }
}
