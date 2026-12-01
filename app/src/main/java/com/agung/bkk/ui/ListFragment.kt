package com.agung.bkk.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.agung.bkk.R
import com.agung.bkk.data.Berita
import com.agung.bkk.data.Lowongan
import com.agung.bkk.data.Perusahaan
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

abstract class ListFragment<T> : Fragment(R.layout.fragment_list) {

    abstract val vm: PagedViewModel<T>
    abstract fun createAdapter(): ListAdapter<T, *>

    @get:StringRes
    abstract val searchHint: Int
    open val tipeFilter: List<String> = emptyList()
    open val fieldFilter: List<String> = emptyList()
    open val locationFilter: List<String> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val searchLayout = view.findViewById<TextInputLayout>(R.id.searchLayout)
        val etSearch = view.findViewById<TextInputEditText>(R.id.etSearch)
        val filterScroll = view.findViewById<HorizontalScrollView>(R.id.filterScroll)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroup)
        val filterScrollField = view.findViewById<HorizontalScrollView>(R.id.filterScrollField)
        val chipGroupField = view.findViewById<ChipGroup>(R.id.chipGroupField)
        val filterScrollLocation = view.findViewById<HorizontalScrollView>(R.id.filterScrollLocation)
        val chipGroupLocation = view.findViewById<ChipGroup>(R.id.chipGroupLocation)
        val swipe = view.findViewById<SwipeRefreshLayout>(R.id.swipe)
        val recycler = view.findViewById<RecyclerView>(R.id.recycler)
        val stateView = view.findViewById<View>(R.id.stateView)
        val tvState = view.findViewById<TextView>(R.id.tvState)
        val btnRetry = view.findViewById<Button>(R.id.btnRetry)
        val progressMore = view.findViewById<LinearProgressIndicator>(R.id.progressMore)

        val adapter = createAdapter()

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        searchLayout.hint = getString(searchHint)
        etSearch.setText(vm.query)
        etSearch.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                vm.query = v.text?.toString()
                vm.refresh(clear = true)
                val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(v.windowToken, 0)
                true
            } else false
        }
        etSearch.doAfterTextChanged { text ->
            if (text.isNullOrEmpty() && !vm.query.isNullOrEmpty()) {
                vm.query = null
                vm.refresh(clear = true)
            }
        }

        fun setupFilter(
            scroll: HorizontalScrollView,
            group: ChipGroup,
            options: List<String>,
            getCurrentValue: () -> String?,
            onSelected: (String?) -> Unit
        ) {
            if (options.isEmpty()) return
            scroll.isVisible = true
            group.removeAllViews()
            val currentValue = getCurrentValue()
            options.forEachIndexed { index, nama ->
                val chip = layoutInflater.inflate(R.layout.item_chip, group, false) as Chip
                chip.id = View.generateViewId()
                chip.text = nama
                group.addView(chip)
                val aktif = if (currentValue == null) index == 0 else currentValue == nama
                if (aktif) group.check(chip.id)
            }
            group.setOnCheckedStateChangeListener { g, ids ->
                val id = ids.firstOrNull()
                val nama = if (id != null) g.findViewById<Chip>(id)?.text?.toString() else options.first()
                val baru = if (nama == null || nama == options.first()) null else nama
                if (baru != getCurrentValue()) {
                    onSelected(baru)
                }
            }
        }

        setupFilter(filterScroll, chipGroup, tipeFilter, { vm.type }) { baru ->
            vm.type = baru
            vm.refresh(clear = true)
        }
        setupFilter(filterScrollField, chipGroupField, fieldFilter, { vm.field }) { baru ->
            vm.field = baru
            vm.refresh(clear = true)
        }
        setupFilter(filterScrollLocation, chipGroupLocation, locationFilter, { vm.location }) { baru ->
            vm.location = baru
            vm.refresh(clear = true)
        }

        swipe.setColorSchemeResources(R.color.bkk_blue, R.color.bkk_orange)
        swipe.setOnRefreshListener { vm.refresh() }
        swipe.setOnChildScrollUpCallback { _, _ -> recycler.canScrollVertically(-1) }
        btnRetry.setOnClickListener { vm.refresh() }

        recycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val lm = rv.layoutManager as LinearLayoutManager
                if (lm.findLastVisibleItemPosition() >= lm.itemCount - 3) vm.loadMore()
            }
        })

        fun render() {
            val kosong = vm.items.value.isNullOrEmpty()
            val memuat = vm.loading.value == true
            val error = vm.error.value
            stateView.isVisible = kosong && !memuat
            tvState.text = error ?: getString(R.string.data_kosong)
            btnRetry.isVisible = error != null
        }

        vm.loadInitial()

        vm.items.observe(viewLifecycleOwner) {
            adapter.submitList(it)
            render()
        }
        vm.loading.observe(viewLifecycleOwner) {
            swipe.isRefreshing = it
            render()
        }
        vm.loadingMore.observe(viewLifecycleOwner) { progressMore.isVisible = it }
        vm.error.observe(viewLifecycleOwner) { pesan ->
            render()
            if (pesan != null && !vm.items.value.isNullOrEmpty()) {
                Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
                vm.clearError()
            }
        }
    }
}

class JobsFragment : ListFragment<Lowongan>() {
    override val vm by viewModels<JobsViewModel>()
    override val searchHint = R.string.cari_lowongan
    override val tipeFilter = listOf("Semua Tipe", "Penuh Waktu", "Kontrak", "Magang", "Paruh Waktu")
    override val fieldFilter = listOf("Semua Bidang", "Teknologi Informasi", "Teknik Mesin", "Akuntansi", "Pemasaran", "Lainnya")
    override val locationFilter = listOf("Semua Lokasi", "Surakarta", "Semarang", "Yogyakarta", "Jakarta", "Luar Daerah")
    override fun createAdapter() = LowonganAdapter {
        DetailActivity.open(requireContext(), DetailActivity.TYPE_JOB, it.id)
    }
}

class NewsFragment : ListFragment<Berita>() {
    override val vm by viewModels<NewsViewModel>()
    override val searchHint = R.string.cari_berita
    override fun createAdapter() = BeritaAdapter {
        DetailActivity.open(requireContext(), DetailActivity.TYPE_NEWS, it.id)
    }
}

class CompaniesFragment : ListFragment<Perusahaan>() {
    override val vm by viewModels<CompaniesViewModel>()
    override val searchHint = R.string.cari_perusahaan
    override val locationFilter = listOf("Semua Kota", "Surakarta", "Semarang", "Yogyakarta", "Jakarta", "Luar Kota")
    override fun createAdapter() = PerusahaanAdapter {
        DetailActivity.open(requireContext(), DetailActivity.TYPE_COMPANY, it.id)
    }
}
