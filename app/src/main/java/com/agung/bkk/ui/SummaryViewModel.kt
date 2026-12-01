package com.agung.bkk.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agung.bkk.data.ApiClient
import com.agung.bkk.util.ApiError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class SummaryFieldItem(
    val name: String,
    val count: Int,
    val percentage: Int
)

class SummaryViewModel : ViewModel() {

    private val _totalJobs = MutableLiveData(0)
    val totalJobs: LiveData<Int> = _totalJobs

    private val _items = MutableLiveData<List<SummaryFieldItem>>(emptyList())
    val items: LiveData<List<SummaryFieldItem>> = _items

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadSummary() {
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val response = ApiClient.api.jobs(page = 1, perPage = 100)
                val jobs = response.data.orEmpty()
                val total = response.meta?.total ?: jobs.size
                _totalJobs.value = total

                val grouped = jobs.groupBy { it.field?.trim().orEmpty().ifBlank { "Lainnya" } }

                val summaryList = grouped.map { (fieldName, list) ->
                    val count = list.size
                    val percent = if (total > 0) (count * 100) / total else 0
                    SummaryFieldItem(
                        name = fieldName,
                        count = count,
                        percentage = percent.coerceIn(5, 100)
                    )
                }.sortedByDescending { it.count }

                _items.value = summaryList
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = ApiError.message(e)
            } finally {
                _loading.value = false
            }
        }
    }
}
