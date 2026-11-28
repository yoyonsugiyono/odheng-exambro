package com.odheng.exambro

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var splashLayout: RelativeLayout
    private lateinit var offlineLayout: RelativeLayout

    private var pendingWebPermissionRequest: PermissionRequest? = null

    private val micPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val req = pendingWebPermissionRequest
        pendingWebPermissionRequest = null
        if (req != null) {
            if (isGranted) {
                req.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE))
            } else {
                req.deny()
                Toast.makeText(
                    this,
                    "Izin mikrofon ditolak. Soal Respon Audio tidak dapat merekam.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =========================================================================
    // PENGATURAN UTAMA (BISA LANGSUNG DIEDIT LEWAT GITHUB WEB EDITOR)
    // =========================================================================
    private val EXAM_URL = "https://odheng.pages.dev/"
    private val EXIT_PIN = "ODH123" // PIN Pengawas untuk menutup aplikasi
    private val DEV_CREDIT = "Pengembang Aplikasi : Yoyon Sugiyono, S.Pd., M.Pd., Gr. (Kepala UPTD SDN Margantoko 2)"
    private val ALLOWED_HOSTS = listOf(
        "odheng.pages.dev",
        "odheng-8ad21.firebaseapp.com",
        "odheng-8ad21.web.app",
        "pages.dev",
        "sdnmargantoko2.sch.id",
        "firebaseapp.com",
        "web.app",
        "googleapis.com",
        "gstatic.com",
        "firebaseio.com",
        "jsdelivr.net",
        "cdnjs.cloudflare.com"
    )
    // =========================================================================

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Blokir Screenshot & Screen Recording
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        // Layar tetap menyala selama ujian
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContentView(R.layout.activity_main)
        enableImmersiveFullscreen()

        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        splashLayout = findViewById(R.id.splashLayout)
        offlineLayout = findViewById(R.id.offlineLayout)

        // Tombol Bilah Atas: Muat Ulang & Keluar (PIN)
        findViewById<Button>(R.id.btnTopReload).setOnClickListener {
            reloadExamPage()
        }
        findViewById<Button>(R.id.btnTopExit).setOnClickListener {
            showExitPinDialog()
        }

        // Tombol Muat Ulang di Layar Offline
        findViewById<Button>(R.id.btnRetry).setOnClickListener {
            reloadExamPage()
        }

        // 2. Konfigurasi WebView (Firebase Auth, KaTeX, localStorage, User-Agent ExamBro)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mediaPlaybackRequiresUserGesture = false
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            userAgentString = "$userAgentString ODHENG-ExamBro/1.3"
        }

        // 3. Kunci navigasi agar siswa tidak bisa membuka tautan luar
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val host = request?.url?.host?.lowercase() ?: return true
                val allowed = ALLOWED_HOSTS.any { host == it || host.endsWith(".$it") }
                if (!allowed) {
                    Toast.makeText(this@MainActivity, "Akses tautan luar diblokir ODHÈNG ExamBro.", Toast.LENGTH_SHORT).show()
                }
                return !allowed
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                progressBar.visibility = View.GONE
                splashLayout.visibility = View.GONE
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    progressBar.visibility = View.GONE
                    splashLayout.visibility = View.GONE
                    offlineLayout.visibility = View.VISIBLE
                }
            }
        }

        // 4. WebChromeClient dengan dukungan izin mikrofon untuk soal Respon Audio
        webView.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest?) {
                if (request == null) return
                val originHost = request.origin?.host?.lowercase() ?: ""
                val isAllowedOrigin = ALLOWED_HOSTS.any { originHost == it || originHost.endsWith(".$it") }
                val wantsAudio = request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)

                if (!isAllowedOrigin || !wantsAudio) {
                    runOnUiThread { request.deny() }
                    return
                }

                runOnUiThread {
                    val hasMic = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED

                    if (hasMic) {
                        request.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE))
                    } else {
                        pendingWebPermissionRequest?.deny()
                        pendingWebPermissionRequest = request
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            }
        }

        webView.loadUrl(EXAM_URL)

        // 5. Aktifkan Screen Pinning Android
        try {
            startLockTask()
        } catch (_: Exception) {
            // ODHÈNG Guard di index.html tetap aktif sebagai pengaman berlapis
        }

        // 6. Blokir Tombol Back & Minta PIN Pengawas untuk Keluar
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showExitPinDialog()
            }
        })
    }

    private fun reloadExamPage() {
        offlineLayout.visibility = View.GONE
        progressBar.visibility = View.VISIBLE
        if (webView.url.isNullOrBlank()) {
            webView.loadUrl(EXAM_URL)
        } else {
            webView.reload()
        }
        Toast.makeText(this, "Memuat ulang halaman ujian...", Toast.LENGTH_SHORT).show()
    }

    private fun showExitPinDialog() {
        val input = EditText(this).apply {
            hint = "Masukkan PIN Pengawas"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        AlertDialog.Builder(this)
            .setTitle("Keluar ODHÈNG ExamBro")
            .setMessage("Masukkan PIN Pengawas untuk menutup aplikasi ujian.\n\n$DEV_CREDIT")
            .setView(input)
            .setPositiveButton("Keluar") { _, _ ->
                if (input.text.toString().trim().equals(EXIT_PIN, ignoreCase = true)) {
                    try { stopLockTask() } catch (_: Exception) {}
                    finishAffinity()
                } else {
                    Toast.makeText(this, "PIN Pengawas salah!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun enableImmersiveFullscreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                )
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enableImmersiveFullscreen()
    }
}
