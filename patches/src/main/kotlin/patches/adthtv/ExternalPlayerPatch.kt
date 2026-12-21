package patches.adthtv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val externalPlayerPatch = bytecodePatch(
    name = "Launch stream in external player",
    description = "Redirects ADTH TV playback to an external video player using Intent.ACTION_VIEW.",
) {
    compatibleWith(COMPAT)

    extendWith("extensions/extension.mpe")

    execute {
        setMediaItemsFingerprint.method.apply {
            val mediaItemClass = "Lcom/google/android/exoplayer2/MediaItem;"
            val playbackPropsClass = "Lcom/google/android/exoplayer2/MediaItem\$PlaybackProperties;"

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

                # Extract MediaItem.playbackProperties (or localConfiguration in newer ExoPlayer)
                iget-object v0, v0, $mediaItemClass->playbackProperties:$playbackPropsClass
                if-eqz v0, :continue_normal

                # Extract Uri from PlaybackProperties
                iget-object v1, v0, $playbackPropsClass->uri:Landroid/net/Uri;

                # Launch external player using only the Uri
                invoke-static {v1}, Lpatches/adthtv/ExternalPlayerHelper;->launchExternalPlayer(Landroid/net/Uri;)V
                return-void

                :continue_normal
                nop
                """.trimIndent()
            )
        }
    }
}
