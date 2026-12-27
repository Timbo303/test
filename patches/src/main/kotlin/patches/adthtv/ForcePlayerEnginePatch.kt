package patches.adthtv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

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

        // 1. Find the method that instantiates IjkMediaPlayer or AndroidMediaPlayer
        var playerCreatorMethod: com.android.tools.smali.dexlib2.iface.Method? = null
        var playerCreatorClass: String? = null

        for (classDef in classes) {
            for (method in classDef.methods) {
                val insns = method.implementation?.instructions ?: continue
                val createsIjkOrAndroid = insns.any { insn ->
                    insn.opcode == Opcode.NEW_INSTANCE &&
                        (((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type?.let {
                            it.contains("IjkMediaPlayer") || it.contains("AndroidMediaPlayer")
                        } == true)
                }
                if (createsIjkOrAndroid) {
                    playerCreatorMethod = method
                    playerCreatorClass = classDef.type
                    break
                }
            }
            if (playerCreatorMethod != null) break
        }

        if (playerCreatorMethod == null) {
            throw PatchException("Could not find any method instantiating IjkMediaPlayer or AndroidMediaPlayer")
        }

        // 2. Look for a zero-arg ()I call inside that method (Settings.getPlayer())
        val insns = playerCreatorMethod.implementation!!.instructions
        val getPlayerCall = insns
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_DIRECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .firstOrNull { it.parameterTypes.isEmpty() && it.returnType == "I" }

        if (getPlayerCall != null) {
            // Patch Settings.getPlayer() directly so it always returns engineId
            val settingsClass = mutableClassDefBy(getPlayerCall.definingClass)
            val targetMethod = settingsClass.methods.first {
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
        } else if (playerCreatorMethod.parameterTypes.firstOrNull() == "I") {
            // Fallback: if playerType is passed in as p1
            val mutableCreator = mutableClassDefBy(playerCreatorClass!!).methods.first {
                it.name == playerCreatorMethod.name && it.parameterTypes == playerCreatorMethod.parameterTypes
            }
            mutableCreator.addInstructions(
                0,
                """
                    const/4 p1, 0x$engineId
                """.trimIndent()
            )
        } else {
            // Diagnostic error showing the exact method signature so we can target it immediately
            throw PatchException(
                "Found player creator ${playerCreatorClass}->${playerCreatorMethod.name}(${playerCreatorMethod.parameterTypes.joinToString("")})${playerCreatorMethod.returnType}, " +
                    "but no ()I getter or (I) parameter was found."
            )
        }
    }
}
