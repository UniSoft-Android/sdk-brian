package com.module.config.views.activities.onboard

import android.os.CountDownTimer
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.magicfluid.magicwallpaper.livewallpaper.views.activities.onboard.OnboardAdapter
import com.module.ads.admob.natives.NativeOnboarding1
import com.module.ads.admob.natives.NativeOnboarding3
import com.module.ads.admob.natives.NativeOnboardingFullscreen1
import com.module.ads.admob.natives.NativeOnboardingFullscreen2
import com.module.ads.remote.FirebaseQuery
import com.module.ads.utils.PurchaseUtils
import com.module.config.R
import com.module.config.databinding.ActivityOnboardBinding
import com.module.config.views.bases.BaseActivity
import com.module.config.views.fragments.onboard.Onboard1Fragment
import com.module.config.views.fragments.onboard.Onboard2Fragment
import com.module.config.views.fragments.onboard.Onboard3Fragment
import com.module.config.views.fragments.onboard.OnboardFull1Fragment
import com.module.config.views.fragments.onboard.OnboardFull2Fragment


class OnboardActivity : BaseActivity<ActivityOnboardBinding>() {

    private var onboardAdapter: OnboardAdapter? = null

    private var countTimer1: CountDownTimer? = null
    private var countTimer2: CountDownTimer? = null

    private val backCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {}
    }

    override fun getLayoutActivity(): Int {
        return R.layout.activity_onboard
    }

    override fun initViews() {
        super.initViews()
        initList()
        onBackPressedDispatcher.addCallback(this, backCallback)
    }

    private fun initList() {
        var listFragment: ArrayList<Fragment>
        if (!PurchaseUtils.isNoAds() && FirebaseQuery.getEnableAds()) {
            if (FirebaseQuery.getIsShowNativeFullScr1() && FirebaseQuery.getIsShowNativeFullScr2()) {
                if (FirebaseQuery.getEnableNativeOnboardingFullscreen1() ||
                    FirebaseQuery.getEnableNativeOnboardingFullscreen2() ||
                    FirebaseQuery.getEnableNativeOnboardingFullscreen1High() ||
                    FirebaseQuery.getEnableNativeOnboardingFullscreen2High()
                ) {
                    listFragment = arrayListOf(
                        Onboard1Fragment.newInstance(),
                        OnboardFull1Fragment.newInstance(),
                        Onboard2Fragment.newInstance(),
                        OnboardFull2Fragment.newInstance(),
                        Onboard3Fragment.newInstance()
                    )
                } else {
                    listFragment = arrayListOf(
                        Onboard1Fragment.newInstance(),
                        Onboard2Fragment.newInstance(),
                        Onboard3Fragment.newInstance()
                    )
                }
            } else if (FirebaseQuery.getIsShowNativeFullScr1()) {
                if (FirebaseQuery.getEnableNativeOnboardingFullscreen1() ||
                    FirebaseQuery.getEnableNativeOnboardingFullscreen1High()
                ) {
                    listFragment = arrayListOf(
                        Onboard1Fragment.newInstance(),
                        OnboardFull1Fragment.newInstance(),
                        Onboard2Fragment.newInstance(),
                        Onboard3Fragment.newInstance()
                    )
                } else {
                    listFragment = arrayListOf(
                        Onboard1Fragment.newInstance(),
                        Onboard2Fragment.newInstance(),
                        Onboard3Fragment.newInstance()
                    )
                }
            } else if (FirebaseQuery.getIsShowNativeFullScr2()) {
                if (FirebaseQuery.getEnableNativeOnboardingFullscreen2() ||
                    FirebaseQuery.getEnableNativeOnboardingFullscreen2High()
                ) {
                    listFragment = arrayListOf(
                        Onboard1Fragment.newInstance(),
                        Onboard2Fragment.newInstance(),
                        OnboardFull2Fragment.newInstance(),
                        Onboard3Fragment.newInstance()
                    )
                } else {
                    listFragment = arrayListOf(
                        Onboard1Fragment.newInstance(),
                        Onboard2Fragment.newInstance(),
                        Onboard3Fragment.newInstance()
                    )
                }
            } else {
                listFragment = arrayListOf(
                    Onboard1Fragment.newInstance(),
                    Onboard2Fragment.newInstance(),
                    Onboard3Fragment.newInstance()
                )
            }
        } else {
            listFragment = arrayListOf(
                Onboard1Fragment.newInstance(),
                Onboard2Fragment.newInstance(),
                Onboard3Fragment.newInstance()
            )
        }

        onboardAdapter = OnboardAdapter(this)
        onboardAdapter?.submitData(listFragment)
        binding.vpOnBoarding.apply {
            offscreenPageLimit = 1
            currentItem = 0
            adapter = onboardAdapter
            orientation = ViewPager2.ORIENTATION_HORIZONTAL
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                private var lastPage = -1

                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    countTimer1?.cancel()
                    countTimer2?.cancel()
                    NativeOnboardingFullscreen1.getInstance().isShowing = false
                    NativeOnboardingFullscreen2.getInstance().isShowing = false

                    if (!PurchaseUtils.isNoAds() && FirebaseQuery.getEnableAds()) {
                        if (FirebaseQuery.getIsShowNativeFullScr1() && FirebaseQuery.getIsShowNativeFullScr2()) {
                            // Nếu vừa từ NativeFull1 (1) sang OB2 (2) hoặc OB1 (0)
                            if (lastPage == 1 && (position == 0 || position == 2)) {
                                logEvent("native_ob_1_scr_complete")
                            }

                            // Nếu vừa từ NativeFull2 (3) sang OB2 (2) hoặc OB3 (4)
                            if (lastPage == 3 && (position == 2 || position == 4)) {
                                logEvent("native_ob_2_scr_complete")
                            }

                            lastPage = position

                            when (position) {
                                1, 3 -> {
                                    if (position == 1) {
                                        startCountdown1()
                                    }
                                    if (position == 3) {
                                        startCountdown2()
                                    }
                                }
                            }
                        } else if (FirebaseQuery.getIsShowNativeFullScr1()) {
                            // Nếu vừa từ NativeFull1 (1) sang OB2 (2) hoặc OB1 (0)
                            if (lastPage == 1 && (position == 0 || position == 2)) {
                                logEvent("native_ob_1_scr_complete")
                            }
                            lastPage = position

                            when (position) {
                                1 -> {
                                    startCountdown1()
                                }
                            }
                        } else if (FirebaseQuery.getIsShowNativeFullScr2()) {
                            // Nếu vừa từ NativeFull2 (3) sang OB2 (2) hoặc OB3 (4)
                            if (lastPage == 2 && (position == 1 || position == 3)) {
                                logEvent("native_ob_2_scr_complete")
                            }
                            lastPage = position

                            when (position) {
                                2 -> {
                                    startCountdown2()
                                }
                            }
                        }
                    }
                }
            })
        }
    }

    fun onNextPage() {
        onboardAdapter?.let {
            if (binding.vpOnBoarding.currentItem + 1 < it.itemCount) {
                binding.vpOnBoarding.currentItem += 1
            }
        }
    }

    private fun startCountdown1() {
        var timeScrollNativeFullScr = FirebaseQuery.getTimeScrollNativeFullScr()
        if (timeScrollNativeFullScr == 0L) {
            timeScrollNativeFullScr = 15000L
        }
        NativeOnboardingFullscreen1.getInstance().isShowing = true
        countTimer1 = object : CountDownTimer(timeScrollNativeFullScr, 1000) {
            override fun onTick(millisUntilFinished: Long) {}
            override fun onFinish() {
                onNextPage()
            }
        }
        countTimer1?.start()
    }

    private fun startCountdown2() {
        var timeScrollNativeFullScr = FirebaseQuery.getTimeScrollNativeFullScr()
        if (timeScrollNativeFullScr == 0L) {
            timeScrollNativeFullScr = 15000L
        }
        NativeOnboardingFullscreen2.getInstance().isShowing = true
        countTimer2 = object : CountDownTimer(timeScrollNativeFullScr, 1000) {
            override fun onTick(millisUntilFinished: Long) {}

            override fun onFinish() {
                onNextPage()
            }
        }
        countTimer2?.start()
    }

    override fun onDestroy() {
        NativeOnboarding1.getInstance().destroyNativeAd()
        NativeOnboarding3.getInstance().destroyNativeAd()
        NativeOnboardingFullscreen1.getInstance().destroyNativeAd()
        NativeOnboardingFullscreen2.getInstance().destroyNativeAd()
        super.onDestroy()
    }
}