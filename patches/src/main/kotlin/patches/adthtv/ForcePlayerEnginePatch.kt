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

        // 1. Resolve the method that instantiates IjkMediaPlayer or AndroidMediaPlayer
        val mutableCreator = createPlayerMethodFingerprint.method
        val creatorClass = createPlayerMethodFingerprint.classDef

        // 2. Look for a zero-arg ()I call inside that method (Settings.getPlayer())
        val getPlayerCall = mutableCreator.instructions
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_DIRECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .firstOrNull { it.parameterTypes.isEmpty() && it.returnType == "I" }

        if (getPlayerCall != null) {
            // Patch Settings.getPlayer() directly so it always returns engineId
            val targetMethod = mutableClassDefBy(getPlayerCall.definingClass)
                .methods
                .first {
                    it.name == getPlayerCall.name &&
                        it.parameterTypes.isEmpty() &&
                        it.returnType == "I"
                }

            targetMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x$engineId
                    return v0
                """.trimIndent()
            )
        } else if (mutableCreator.parameterTypes.firstOrNull() == "I") {
            // Fallback: if playerType is passed in as p1
            mutableCreator.addInstructions(
                0,
                """
                    const/4 p1, 0x$engineId
                """.trimIndent()
            )
        } else {
            // Diagnostic error showing the exact method signature if neither pattern matches
            throw PatchException(
                "Found player creator ${creatorClass.type}->${mutableCreator.name}(${mutableCreator.parameterTypes.joinToString("")})${mutableCreator.returnType}, " +
                    "but no ()I getter or (I) parameter was found."
            )
        }
    }
}
