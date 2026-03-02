package com.module.config.views.bases

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Window
import android.view.WindowManager
import androidx.core.graphics.drawable.toDrawable
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.module.config.R
import com.module.config.utils.LanguageUtils

abstract class BaseDialog<VB : ViewDataBinding>(
    context: Context,
    themeResId: Int = R.style.ThemeDialog
) : Dialog(context, themeResId) {
    lateinit var binding: VB

    init {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        createContentView()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanguageUtils.setLocale(context)
        window?.setLayout(
            ((context.resources.displayMetrics.widthPixels * 0.85).toInt()),
            WindowManager.LayoutParams.WRAP_CONTENT
        )
        initViews()
        onClickViews()
    }

    private fun createContentView() {
        val layoutView = getLayoutDialog()
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), layoutView, null, false)
        setContentView(binding.root)
    }

    abstract fun getLayoutDialog(): Int

    open fun initViews() {}

    open fun onClickViews() {}
}