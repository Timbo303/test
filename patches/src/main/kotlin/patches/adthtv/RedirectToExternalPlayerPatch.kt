package patches.adthtv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val redirectToExternalPlayerPatch = bytecodePatch(
    name = "Redirect stream to external player",
    description = "Bypasses internal ExoPlayer playback and opens the stream URL in an external video player.",
) {
    compatibleWith(COMPAT)

    execute {
        launchExternalPlayerFingerprint.method.addInstructions(
            0,
            """
            # Assumes p0 is 'this' (an Activity or Context) and p1 is the stream URL String.
            # If p0 is not a Context, pass a valid Context register in place of p0.
            invoke-static {p1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
            move-result-object v0

            new-instance v1, Landroid/content/Intent;
            const-string v2, "android.intent.action.VIEW"
            invoke-direct {v1, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

            const-string v2, "video/*"
            invoke-virtual {v1, v0, v2}, Landroid/content/Intent;->setDataAndType(Landroid/net/Uri;Ljava/lang/String;)Landroid/content/Intent;

            const/high16 v2, 0x10000000
            invoke-virtual {v1, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

            invoke-virtual {p0, v1}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
            return-void
            """.trimIndent()
        )
    }
}
