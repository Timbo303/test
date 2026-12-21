package patches.adthtv

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri

object ExternalPlayerHelper {
    @JvmStatic
    fun launchExternalPlayer(streamUri: Uri?) {
        val context = getApplicationContext() ?: return
        if (streamUri == null) return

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

    @SuppressLint("PrivateApi")
    private fun getApplicationContext(): Context? {
        return try {
            val activityThreadClass = Class.forName("android.app.ActivityThread")
            val currentApplicationMethod = activityThreadClass.getMethod("currentApplication")
            currentApplicationMethod.invoke(null) as? Application
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
