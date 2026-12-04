package com.example.teststickyheaderactivity

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.teststickyheaderactivity.databinding.ItemChipListBinding

class TestStickyHeaderAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        TODO("Not yet implemented")
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        TODO("Not yet implemented")
    }

    override fun getItemCount(): Int = 3

    fun isHeader(position: Int) = position == 0

    fun getHeaderView(list: RecyclerView, position: Int): View? {
        return if (position == 1) {
            val binding = ItemChipListBinding.inflate(LayoutInflater.from(list.context), list, false)
            binding.root
        } else null
    }
}