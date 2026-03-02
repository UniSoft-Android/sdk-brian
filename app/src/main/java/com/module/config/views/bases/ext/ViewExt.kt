package com.module.config.views.bases.ext

import android.content.Context
import android.graphics.Paint
import android.text.SpannableString
import android.text.TextPaint
import android.text.style.URLSpan
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.viewbinding.ViewBinding
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

internal const val DISPLAY = 1080

fun View.goneView() {
    visibility = View.GONE
}

fun View.visibleView() {
    visibility = View.VISIBLE
}

fun View.invisibleView() {
    visibility = View.INVISIBLE
}

fun View.isVisible() = visibility == View.VISIBLE

fun View.isInvisible() = visibility == View.INVISIBLE

fun View.isGone() = visibility == View.GONE

fun ViewBinding.goneView() {
    this.root.goneView()
}

fun ViewBinding.visibleView() {
    this.root.visibleView()
}

fun ViewBinding.invisibleView() {
    this.root.invisibleView()
}

fun ViewBinding.isVisible() = this.root.visibility == View.VISIBLE

fun ViewBinding.isInvisible() = this.root.visibility == View.INVISIBLE

fun ViewBinding.isGone() = this.root.visibility == View.GONE

/*Resize View*/
fun View.resizeView(width: Int, height: Int = 0) {
    val pW = context.getWidthScreenPx() * width / DISPLAY
    val pH = if (height == 0) pW else pW * height / width
    val params = layoutParams
    params.let {
        it.width = pW
        it.height = pH
    }
}

fun View.onClick(action: (view: View?) -> Unit) {
    this.setOnClickListener(object : View.OnClickListener {
        override fun onClick(v: View) {
            if (!context.canTouch()) return
            action(v)
        }
    })
}

fun View.onClickAlpha(action: (view: View?) -> Unit) {
    this.setOnCustomTouchViewAlphaNotOther(object : OnCustomClickListener {
        override fun onCustomClick(view: View, event: MotionEvent) {
            if (!context.canTouch()) return
            action(view)
        }
    })
}

fun ImageView.setColorById(context: Context, idColor: Int) {
    setColorFilter(ContextCompat.getColor(context, idColor))
}

fun TabLayout.setUpTabLayout(
    viewPager: ViewPager2,
    listTitle: List<String>,
    setPositionTab: Int = 0
) {
    TabLayoutMediator(this, viewPager) { tab, position ->
        tab.text = listTitle[position]
    }.attach()
    for (indexTab in 0 until this.tabCount) {
        val tab: View = (this.getChildAt(0) as ViewGroup).getChildAt(indexTab)
        tab.background = null
        tab.requestLayout()
    }
    viewPager.setCurrentItem(setPositionTab, false)
}

fun ViewPager2.findCurrentFragment(fragmentManager: FragmentManager): Fragment? {
    return fragmentManager.findFragmentByTag("f$currentItem")
}

fun ViewPager2.findFragmentAtPosition(
    fragmentManager: FragmentManager,
    position: Int
): Fragment? {
    return fragmentManager.findFragmentByTag("f$position")
}

fun TextView.setTextById(idString: Int) {
    text = resources.getString(idString)
}

fun TextView.setTextByString(string: String) {
    text = string
}

val TextView.value: String get() = text.toString().trim()

fun TextView.underlineText() {
    paintFlags = paintFlags or Paint.UNDERLINE_TEXT_FLAG
}

fun TextView.removeUnderlines() {
    val spannable = SpannableString(text)
    for (u in spannable.getSpans(0, spannable.length, URLSpan::class.java)) {
        spannable.setSpan(object : URLSpan(u.url) {
            override fun updateDrawState(textPaint: TextPaint) {
                super.updateDrawState(textPaint)
                textPaint.isUnderlineText = false
            }
        }, spannable.getSpanStart(u), spannable.getSpanEnd(u), 0)
    }
    text = spannable
}

fun TextView.setTextColorById(idColor: Int) {
    this.setTextColor(ContextCompat.getColor(context, idColor))
}