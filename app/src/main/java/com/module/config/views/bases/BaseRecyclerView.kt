package com.module.config.views.bases

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView

abstract class BaseRecyclerView<VB : ViewDataBinding, T> :
    RecyclerView.Adapter<BaseRecyclerView<VB, T>.ViewHolder>() {

    abstract fun getItemLayout(): Int

    abstract fun submitData(newData: List<T>)

    abstract fun setData(binding: VB, item: T, layoutPosition: Int)

    open fun onClickViews(binding: VB, item: T, layoutPosition: Int) {}

    val list: MutableList<T> = mutableListOf()
    var context: Context? = null
        private set

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        context = parent.context
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                getItemLayout(),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindData(list[position], position)
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(val binding: VB) : RecyclerView.ViewHolder(binding.root) {

        fun bindData(item: T, position: Int) {
            onClickViews(binding, item, position)
            setData(binding, item, position)
        }
    }
}