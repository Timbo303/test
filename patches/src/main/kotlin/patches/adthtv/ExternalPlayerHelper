package app.template.extension

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri

@SuppressLint("StaticFieldLeak")
object ExternalPlayerHelper {
    private var appContext: Context? = null

    @JvmStatic
    fun setContext(context: Context?) {
        if (context != null && appContext == null) {
            appContext = context.applicationContext ?: context
        }
    }

    @JvmStatic
    fun launchFromMediaItems(mediaItems: List<Any>?): Boolean {
        val firstItem = mediaItems?.firstOrNull() ?: return false
        val streamUri = extractUri(firstItem) ?: return false
        val context = getContext() ?: return false

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(streamUri, "video/*")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun extractUri(mediaItem: Any): Uri? {
        return try {
            // ExoPlayer / Media3 MediaItem.playbackProperties (or localConfiguration)
            val field = mediaItem.javaClass.fields.firstOrNull {
                it.name == "playbackProperties" || it.name == "localConfiguration"
            } ?: return null
            val config = field.get(mediaItem) ?: return null
            val uriField = config.javaClass.getField("uri")
            uriField.get(config) as? Uri
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    @SuppressLint("PrivateApi")
    private fun getContext(): Context? {
        appContext?.let { return it }
        return try {
            val activityThread = Class.forName("android.app.ActivityThread")
            val currentApp = activityThread.getMethod("currentApplication").invoke(null) as? Application
            currentApp?.applicationContext?.also { appContext = it }
        } catch (e: Exception) {
            null
        }
    }
}
