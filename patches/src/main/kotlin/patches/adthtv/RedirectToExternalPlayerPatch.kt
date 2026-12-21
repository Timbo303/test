package patches.adthtv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val redirectToExternalPlayerPatch = bytecodePatch(
    name = "Redirect ExoPlayer setMediaItems to external player",
    description = "Extracts the MediaItem URI in setMediaItems and opens it in an external video player.",
) {
    compatibleWith(COMPATIBILITY_ADTH_TV)

    execute {
        setMediaItemsFingerprint.method.addInstructions(
            0,
            """
            # Guard against an empty MediaItem list
            invoke-interface {p1}, Ljava/util/List;->isEmpty()Z
            move-result v0
            if-eqz v0, :cond_continue
            return-void

            :cond_continue
            # Get first MediaItem: MediaItem item = (MediaItem) p1.get(0)
            const/4 v0, 0x0
            invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Lcom/google/android/exoplayer2/MediaItem;

            # Extract Uri: Uri uri = item.playbackProperties.uri
            # Reuse p1 to hold the Uri so we stay within .registers 4
            iget-object v0, v0, Lcom/google/android/exoplayer2/MediaItem;->playbackProperties:Lcom/google/android/exoplayer2/MediaItem${'$'}PlaybackProperties;
            if-eqz v0, :cond_exit
            iget-object p1, v0, Lcom/google/android/exoplayer2/MediaItem${'$'}PlaybackProperties;->uri:Landroid/net/Uri;

            # Build Intent(Intent.ACTION_VIEW) in v0
            new-instance v0, Landroid/content/Intent;
            const-string p2, "android.intent.action.VIEW"
            invoke-direct {v0, p2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

            # Set data and MIME type: intent.setDataAndType(uri, "video/*")
            const-string p2, "video/*"
            invoke-virtual {v0, p1, p2}, Landroid/content/Intent;->setDataAndType(Landroid/net/Uri;Ljava/lang/String;)Landroid/content/Intent;

            # Add FLAG_ACTIVITY_NEW_TASK (0x10000000) required when launching from Application context
            const/high16 p2, 0x10000000
            invoke-virtual {v0, p2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

            # Obtain Application Context via ActivityThread.currentApplication()
            invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
            move-result-object p1
            if-eqz p1, :cond_exit

            invoke-virtual {p1, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

            :cond_exit
            return-void
            """.trimIndent()
        )
    }
}
