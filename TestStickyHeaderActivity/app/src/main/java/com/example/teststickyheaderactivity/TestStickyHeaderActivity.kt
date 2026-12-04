package com.example.teststickyheaderactivity

import android.app.Activity
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.teststickyheaderactivity.databinding.ActivityTestStickyHeaderBinding

class TestStickyHeaderActivity: AppCompatActivity() {

    private lateinit var adapter: TestStickyHeaderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = DataBindingUtil.setContentView<ActivityTestStickyHeaderBinding>(this, R.layout.activity_test_sticky_header)

        adapter = TestStickyHeaderAdapter()

        binding.rv.adapter = adapter
        binding.rv.addItemDecoration(StickyHeaderItemDecoration(object: StickyHeaderItemDecoration.SectionCallback {
            override fun isHeader(position: Int): Boolean {
                return false
            }

            override fun getHeaderLayoutView(list: RecyclerView, position: Int): View? {
                return null
            }
        }))
    }
}