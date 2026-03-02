package com.module.config.views.bases

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding


abstract class BaseActivity<VB : ViewDataBinding> : AppCompatActivity() {
    lateinit var binding: VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanguageUtils.setLocale(this)
        val layoutView = getLayoutActivity()
        if (!::binding.isInitialized) {
            binding = DataBindingUtil.setContentView(this, layoutView)
        }
        binding.lifecycleOwner = this
        setupFullScreenMode()

        initViews()
        onClickViews()
        observerData()
    }

    abstract fun getLayoutActivity(): Int

    open fun initViews() {}

    open fun onClickViews() {}

    open fun observerData() {}

    override fun onResume() {
        super.onResume()
        // Đảm bảo ẩn lại khi quay lại app (rất quan trọng)
        hideSystemBars()
        AppMetricaTracking.reportOnResume(this)
    }

    override fun onPause() {
        super.onPause()
        AppMetricaTracking.reportOnPause(this)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    // Thêm vào onCreate() hoặc sau khi setContentView()
    private fun setupFullScreenMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ (API 30+)
            window.setDecorFitsSystemWindows(false) // Quan trọng: cho phép content vẽ dưới system bars

            val controller = window.insetsController
            if (controller != null) {
                // Ẩn cả status bar và navigation bar
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())

                // RẤT QUAN TRỌNG: Cho phép người dùng swipe để hiện tạm thời
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            // Android 10 trở xuống
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    )
        }

        // Đảm bảo lại khi resume (rất quan trọng với game/video)
        window.decorView.setOnSystemUiVisibilityChangeListener { visibility ->
            if (visibility and View.SYSTEM_UI_FLAG_FULLSCREEN == 0) {
                // Người dùng đã swipe lên → ẩn lại sau 3 giây (tùy chọn)
                window.decorView.postDelayed({
                    hideSystemBars()
                }, 3000)
            }
        }
    }

    // Hàm hỗ trợ để gọi lại khi cần ẩn lại (ví dụ sau khi người dùng tương tác xong)
    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    )
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val localeUpdatedContext = LanguageUtils.setLocale(newBase)
        super.attachBaseContext(localeUpdatedContext)
    }

    fun logEvent(event: String, bundle: Bundle? = null) {
        FirebaseTracking.logEvent(this, event, bundle)
    }
}