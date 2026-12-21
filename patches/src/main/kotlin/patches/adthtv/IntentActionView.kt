package patches.adthtv

import android.content.Context
import android.content.Intent
import android.net.Uri

object ExternalPlayerHelper {
    @JvmStatic
    fun launchExternalPlayer(context: Context?, streamUri: Uri?) {
        if (context == null || streamUri == null) return

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(streamUri, "video/*")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
