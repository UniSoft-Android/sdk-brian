package com.module.config.views.bases

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import com.module.ads.tracking.FirebaseTracking

abstract class BaseFragment<VB : ViewDataBinding> : Fragment() {
    lateinit var binding: VB

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val layoutView = getLayoutFragment()
        binding = DataBindingUtil.inflate(inflater, layoutView, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        onClickViews()
        observerData()
    }

    abstract fun getLayoutFragment(): Int

    open fun initViews() {}

    open fun onClickViews() {}

    open fun observerData() {}

    fun logEvent(event: String, bundle: Bundle? = null) {
        activity?.let { act ->
            FirebaseTracking.logEvent(act, event, bundle)
        }
    }
}