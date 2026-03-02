package com.module.config.views.activities.language

import android.content.Intent
import androidx.activity.viewModels
import com.brian.ads.admob.aoa.ResumeAdsManager
import com.brian.ads.admob.natives.NativeInApp
import com.brian.ads.remote.FirebaseQuery
import com.brian.ads.utils.FlowUtils
import com.brian.ads.utils.PurchaseUtils
import com.module.ads.admob.natives.NativeLanguageAll
import com.module.ads.callback.CallbackNative
import com.module.config.R
import com.module.config.app.AdPlaceName
import com.module.config.app.AppConstants
import com.module.config.databinding.ActivityLanguageBinding
import com.module.config.models.LanguageModel
import com.module.config.views.bases.BaseActivity
import com.module.config.views.bases.ext.goneView

class LanguageActivity : BaseActivity<ActivityLanguageBinding>() {
    private val mViewModel: LanguageViewModel by viewModels()
    private var languageAdapter: LanguageAdapter? = null
    private var listLanguage = arrayListOf<LanguageModel>()

    private var isAdShown = false
    private var isFirstResume = true

    override fun getLayoutActivity(): Int {
        return R.layout.activity_language
    }

    override fun initViews() {
        super.initViews()
        initAdmob()
        initList()
        binding.ivDone.alpha = 0.5f
        binding.ivDone.isEnabled = false

        if (FlowUtils.isSession2()) {
            logEvent("language_1_ss_view")
        } else {
            logEvent("language_1_view")
        }
    }

    override fun onResume() {
        super.onResume()
        if (PurchaseUtils.isNoAds(this) || !FirebaseQuery.getEnableAds()) {
            binding.lnNative.goneView()
        }
        // Bỏ qua lần onResume đầu tiên ngay sau onCreate
        if (isFirstResume) {
            isFirstResume = false
            return
        }

        if (!ResumeAdsManager.shouldReloadAd) {
            // Load lại và hiển thị quảng cáo mới trong onResume
            isAdShown = false // Reset để cho phép hiển thị quảng cáo mới
            NativeInApp.getInstance().destroy("native_language") // Xóa quảng cáo cũ
            showOrLoadNativeAd() // Load và hiển thị quảng cáo mới
        } else {
            ResumeAdsManager.shouldReloadAd = false
        }
    }

    private fun initAdmob() {
        showOrLoadNativeAd()
        // load native dup
        NativeInApp.getInstance().preLoad(
            this,
            "ca-app-pub-3940256099942544/2247696110",
            "ca-app-pub-3940256099942544/2247696110",
            "native_language_dup"
        )
    }

    private fun showOrLoadNativeAd() {
        if ((NativeInApp.getInstance().getNativeAd("native_language") != null) && !isAdShown) {
            NativeInApp.getInstance().showAds(
                this,
                mBinding.lnNative,
                AdPlaceName.NATIVE_LANGUAGE.name.lowercase()
            )
            isAdShown = true
        } else if (!isAdShown) {
            NativeLanguageAll.getInstance().setCallbackNative(object : CallbackNative {
                override fun onLoaded() {
                    if (!isAdShown && (NativeLanguageAll.nativeAdHigh != null || NativeLanguageAll.nativeAdNormal != null)) {
                        NativeLanguageAll.getInstance().showAdsAll(
                            this@LanguageActivity,
                            mBinding.lnNative,
                            AdPlaceName.NATIVE_LANGUAGE.name.lowercase()
                        )
                    }
                }

                override fun onFailed() {
                    mBinding.lnNative.goneView()
                }

                override fun onAdImpression() {}
            })
            NativeLanguageAll.getInstance().loadAdsAll(this)
        }
    }

    private fun initList() {
        listLanguage.clear()
        listLanguage.addAll(mViewModel.listLanguageFull)

        mViewModel.getLanguageDevice()?.let { language ->
            if (language in listLanguage) {
                val data = language.copy()
                listLanguage.remove(language)
                listLanguage.add(0, data)
            }
        }

        languageAdapter = LanguageAdapter() { languageModel, position ->
            logEvent("language_1_click_language")
            val intent = Intent(this@LanguageActivity, LanguageDupActivity::class.java)
            intent.putExtra(AppConstants.OBJ_LANGUAGE, languageModel)
            intent.putExtra(AppConstants.POSITION_LANGUAGE_SELECTED, position)
            startActivity(intent)
            overridePendingTransition(0, 0)
            finish()
        }
        languageAdapter?.submitData(listLanguage)

        mBinding.rvLanguage.apply {
            setHasFixedSize(true)
            adapter = languageAdapter
        }
    }

    override fun onBackPressed() {}

    override fun onDestroy() {
        NativeLanguageAll.getInstance().destroyAd()
        super.onDestroy()
    }
}