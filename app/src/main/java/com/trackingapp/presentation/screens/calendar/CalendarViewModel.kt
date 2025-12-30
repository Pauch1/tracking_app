package com.trackingapp.presentation.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trackingapp.di.IoDispatcher
import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.repository.MediaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class CalendarUiState(
    val datesWithMedia: Set<LocalDate> = emptySet(),
    val selectedDate: LocalDate? = null,
    val selectedDateMedia: List<MediaItem> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val mediaRepository: MediaRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadCurrentMonth()
    }

    private fun loadCurrentMonth() {
        val currentMonth = YearMonth.now()
        loadMonth(currentMonth)
    }

    fun loadMonth(yearMonth: YearMonth) {
        viewModelScope.launch(ioDispatcher) {
            mediaRepository.getDatesWithMedia(yearMonth.year, yearMonth.monthValue)
                .collect { dates ->
                    _uiState.update {
                        it.copy(datesWithMedia = dates.toSet())
                    }
                }
        }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date, isLoading = true) }
        
        viewModelScope.launch(ioDispatcher) {
            mediaRepository.getMediaByDate(date)
                .collect { media ->
                    _uiState.update {
                        it.copy(
                            selectedDateMedia = media,
                            isLoading = false
                        )
                    }
                }
        }
    }
}
