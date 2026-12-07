package com.vertex2openai

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private var retries = 0

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
        }
        webView.webViewClient = object : WebViewClient() {
            override fun onReceivedError(
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                // Server may still be booting; retry a few times before giving up.
                if (retries < 10) {
                    retries++
                    view?.postDelayed({ view.loadUrl(SERVER_URL) }, 1200)
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "服务启动失败：$description",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        // Keep the Python server alive while the app is in background.
        val intent = Intent(this, ServerService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        Log.i(TAG, "loading $SERVER_URL")
        webView.loadUrl(SERVER_URL)
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "V2OA"
        private const val SERVER_URL = "http://127.0.0.1:7860/"
    }
}
