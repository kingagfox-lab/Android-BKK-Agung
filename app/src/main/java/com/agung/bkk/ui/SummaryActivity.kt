package com.agung.bkk.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.agung.bkk.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.progressindicator.LinearProgressIndicator

class SummaryActivity : AppCompatActivity() {

    private val viewModel by viewModels<SummaryViewModel>()
    private val summaryAdapter = SummaryAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_summary)

        val rootSummary = findViewById<View>(R.id.rootSummary)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val swipe = findViewById<SwipeRefreshLayout>(R.id.swipe)
        val tvTotalJobs = findViewById<TextView>(R.id.tvTotalJobs)
        val rvSummary = findViewById<RecyclerView>(R.id.rvSummary)
        val progress = findViewById<ProgressBar>(R.id.progress)
        val errorView = findViewById<LinearLayout>(R.id.errorView)
        val tvError = findViewById<TextView>(R.id.tvError)
        val btnRetry = findViewById<Button>(R.id.btnRetry)

        ViewCompat.setOnApplyWindowInsetsListener(rootSummary) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.ringkasan_bidang)

        rvSummary.layoutManager = LinearLayoutManager(this)
        rvSummary.adapter = summaryAdapter

        swipe.setColorSchemeResources(R.color.bkk_blue, R.color.bkk_orange)
        swipe.setOnRefreshListener { viewModel.loadSummary() }
        btnRetry.setOnClickListener { viewModel.loadSummary() }

        viewModel.totalJobs.observe(this) { total ->
            tvTotalJobs.text = getString(R.string.lowongan_tersedia, total)
        }

        viewModel.items.observe(this) { items ->
            summaryAdapter.submitList(items)
        }

        viewModel.loading.observe(this) { loading ->
            progress.isVisible = loading && summaryAdapter.currentList.isEmpty()
            swipe.isRefreshing = loading && summaryAdapter.currentList.isNotEmpty()
            if (loading) errorView.isVisible = false
        }

        viewModel.error.observe(this) { err ->
            if (err != null && summaryAdapter.currentList.isEmpty()) {
                tvError.text = err
                errorView.isVisible = true
            } else {
                errorView.isVisible = false
            }
        }

        viewModel.loadSummary()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        fun open(context: Context) {
            context.startActivity(Intent(context, SummaryActivity::class.java))
        }
    }
}

class SummaryAdapter : ListAdapter<SummaryFieldItem, SummaryAdapter.VH>(Diff) {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvFieldName: TextView = view.findViewById(R.id.tvFieldName)
        val tvJobCount: TextView = view.findViewById(R.id.tvJobCount)
        val progressField: LinearProgressIndicator = view.findViewById(R.id.progressField)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH = VH(
        LayoutInflater.from(parent.context).inflate(R.layout.item_summary_field, parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        with(holder) {
            tvFieldName.text = item.name
            tvJobCount.text = itemView.context.getString(R.string.lowongan_tersedia, item.count)
            progressField.progress = item.percentage
        }
    }

    object Diff : DiffUtil.ItemCallback<SummaryFieldItem>() {
        override fun areItemsTheSame(a: SummaryFieldItem, b: SummaryFieldItem) = a.name == b.name
        override fun areContentsTheSame(a: SummaryFieldItem, b: SummaryFieldItem) = a == b
    }
}
