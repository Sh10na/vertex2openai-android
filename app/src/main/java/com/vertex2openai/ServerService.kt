package com.vertex2openai

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform

/**
 * Hosts the Python/FastAPI server in a foreground service so Android does not
 * kill it when the UI goes to background.
 */
class ServerService : Service() {

    private var started = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(NOTIF_ID, buildNotification("正在启动服务…"))

        if (started) return
        started = true

        Thread {
            try {
                if (!Python.isStarted()) {
                    Python.start(AndroidPlatform(applicationContext))
                }
                val py = Python.getInstance()
                val launcher = py.getModule("launcher")
                Log.i(TAG, "starting python server, state dir = ${filesDir.absolutePath}")
                launcher.callAttr("start_server", filesDir.absolutePath, API_KEY, PORT)
            } catch (t: Throwable) {
                Log.e(TAG, "python server crashed", t)
                notify("服务异常：${t.message}")
            }
        }.apply { name = "py-server" }.start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID, "服务运行状态", NotificationManager.IMPORTANCE_LOW
            ).apply { description = "保持本地 API 服务运行" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun buildNotification(text: String): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Vertex2OpenAI")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setOngoing(true)
            .build()
    }

    private fun notify(text: String) {
        getSystemService(NotificationManager::class.java).notify(NOTIF_ID, buildNotification(text))
    }

    companion object {
        private const val TAG = "V2OA"
        private const val CHANNEL_ID = "vertex2openai"
        private const val NOTIF_ID = 1001

        // Change these before building if you want different credentials.
        private const val API_KEY = "123456"
        private const val PORT = 7860
    }
}
