package com.module.config.views.activities.splash

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.CountDownTimer
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.brian.ads.admob.banner.BannerInApp
import com.brian.ads.admob.inters.IntersInApp
import com.brian.ads.callback.CallbackAd
import com.brian.ads.callback.OnInterListener
import com.brian.ads.utils.FlowUtils
import com.module.config.R
import com.module.config.databinding.ActivitySplashBinding
import com.module.config.views.activities.language.LanguageActivity
import com.module.config.views.bases.BaseActivity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "SplashActivity"
internal const val ACTION_UNINSTALL = "ACTION_UNINSTALL"
internal const val TIME_DELAY = 90000L

class SplashActivity : BaseActivity<ActivitySplashBinding>() {

    private var isNextActivity = AtomicBoolean(false)
    private var jobTimeout: Job? = null
    private var countDownTimer: CountDownTimer? = null

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                logEvent("popup_permission_notification_accept")
            } else {
                logEvent("popup_permission_notification_deny")
            }
        }

    private val backCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {}
    }

    override fun getLayoutActivity(): Int {
        return R.layout.activity_splash
    }

    override fun initViews() {
        super.initViews()
        initProgressLoading()
        initAds()

        if (FlowUtils.isSession2()) {
            logEvent("splash_ss_view")
        } else {
            logEvent("splash_view")
        }
        onBackPressedDispatcher.addCallback(this, backCallback)
    }

    private fun initProgressLoading() {
        val interval = 300L     // Cập nhật mỗi 300ms
        jobTimeout = lifecycleScope.launch {
            delay(TIME_DELAY)
            if (isActive) {
                nextActivity()
            }
        }
    }

    private fun initPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                logEvent("popup_permission_notification_view")
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun initAds() {
        BannerInApp.getInstance().loadAndShow(
            this,
            binding.lnBanner,
            "ca-app-pub-3940256099942544/6300978111",
            false,
            null
        )

        IntersInApp.getInstance().loadAds(
            this,
            "ca-app-pub-3940256099942544/1033173712",
            "ca-app-pub-3940256099942544/1033173712",
            "inter_splash",
            false,
            object : OnInterListener() {
                override fun onAdLoaded() {
                    super.onAdLoaded()
                    IntersInApp.getInstance().showInters(
                        this@SplashActivity,
                        "inter_splash",
                        0L,
                        false,
                        object : CallbackAd {
                            override fun onNextAction() {
                                nextActivity()
                            }
                        }
                    )
                }
            }
        )
    }

    private fun nextActivity() {
        if (isNextActivity.getAndSet(true)) {
            return
        }
        val intent = Intent(this, LanguageActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        jobTimeout?.cancel()
        super.onDestroy()
    }
}