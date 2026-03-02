package com.module.config.views.bases

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.module.config.R
import com.module.config.utils.LanguageUtils

abstract class BaseBottomSheetDialog<VB : ViewDataBinding>(
    context: Context,
    themeResId: Int = R.style.ThemeBottomSheetDialog
) : BottomSheetDialog(context, themeResId) {

    lateinit var binding: VB

    init {
        createContentView()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanguageUtils.setLocale(context)

        initViews()
        onClickViews()
    }

    private fun createContentView() {
        val layoutView = getLayoutDialog()
        if (!::binding.isInitialized) {
            binding = DataBindingUtil.inflate(LayoutInflater.from(context), layoutView, null, false)
        }
        setContentView(binding.root)
    }

    abstract fun getLayoutDialog(): Int

    open fun initViews() {}

    open fun onClickViews() {}
}