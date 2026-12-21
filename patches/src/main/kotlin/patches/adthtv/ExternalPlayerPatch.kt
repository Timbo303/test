package patches.adthtv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val externalPlayerPatch = bytecodePatch(
    name = "Launch stream in external player",
    description = "Redirects ADTH TV playback to an external video player using Intent.ACTION_VIEW.",
) {
    compatibleWith(COMPAT)

    extendWith("extensions/extension.mpe")

    execute {
        setMediaItemsFingerprint.method.apply {
            // Find the Context field on ExoPlayerImpl / SimpleExoPlayer
            val contextField = setMediaItemsFingerprint.classDef.fields.firstOrNull {
                it.type == "Landroid/content/Context;"
            } ?: error("Could not find Context field on ${setMediaItemsFingerprint.classDef.type}")

            // Note: Verify exact MediaItem & PlaybackProperties class names in your APK's ExoPlayer package
            // Common ExoPlayer 2: Lcom/google/android/exoplayer2/MediaItem;
            // Media3: Landroidx/media3/common/MediaItem;
            val mediaItemClass = "Lcom/google/android/exoplayer2/MediaItem;"
            val playbackPropsClass = "Lcom/google/android/exoplayer2/MediaItem\$PlaybackProperties;"

            // Ensure the method has enough local registers (v0, v1, v2) or adjust to existing registers
            addInstructions(
                0,
                """
                # Check if List<MediaItem> (p1) is non-empty
                invoke-interface {p1}, Ljava/util/List;->isEmpty()Z
                move-result v0
                if-nez v0, :continue_normal

                # Get MediaItem at index 0
                const/4 v0, 0x0
                invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $mediaItemClass

                # Extract MediaItem.playbackProperties (or localConfiguration in newer ExoPlayer/Media3)
                iget-object v0, v0, $mediaItemClass->playbackProperties:$playbackPropsClass
                if-eqz v0, :continue_normal

                # Extract Uri from PlaybackProperties
                iget-object v1, v0, $playbackPropsClass->uri:Landroid/net/Uri;

                # Load Context from this (p0)
                iget-object v0, p0, ${setMediaItemsFingerprint.classDef.type}->${contextField.name}:Landroid/content/Context;

                # Launch external player and return early
                invoke-static {v0, v1}, Lapp/template/extension/ExternalPlayerHelper;->launchExternalPlayer(Landroid/content/Context;Landroid/net/Uri;)V
                return-void

                :continue_normal
                nop
                """.trimIndent()
            )
        }
    }
}
