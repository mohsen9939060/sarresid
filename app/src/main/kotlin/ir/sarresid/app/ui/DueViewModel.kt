package ir.sarresid.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ir.sarresid.app.core.Clock
import ir.sarresid.app.core.DueFormLogic
import ir.sarresid.app.core.DueFormState
import ir.sarresid.app.core.DueLogic
import ir.sarresid.app.core.DueTemplate
import ir.sarresid.app.core.MoneyUnit
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueRepository
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** وضعیت صفحه‌ی اصلی و فرم. فرم داخل ViewModel می‌ماند تا با چرخش صفحه از بین نرود. */
class DueViewModel(
    private val repository: DueRepository,
    private val settings: SettingsStore,
    /** بعد از هر تغییر سررسیدها صدا زده می‌شود تا هشدارها از نو برنامه‌ریزی شوند. */
    private val onDuesChanged: () -> Unit = {}
) : ViewModel() {

    private val _dues = MutableStateFlow<List<DueEntity>?>(null)
    /** null یعنی هنوز در حال بارگذاری. */
    val dues: StateFlow<List<DueEntity>?> = _dues.asStateFlow()

    private val _unit = MutableStateFlow(settings.getUnit())
    val unit: StateFlow<MoneyUnit> = _unit.asStateFlow()

    private val _form = MutableStateFlow<DueFormState?>(null)
    /** null یعنی فرم بسته است. */
    val form: StateFlow<DueFormState?> = _form.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeActive().collect { list -> _dues.value = list }
        }
    }

    fun setUnit(unit: MoneyUnit) {
        settings.setUnit(unit)
        _unit.value = unit
    }

    /** فرم تازه؛ اگر [dueEpochDay] داده شود (مثلاً روز انتخاب‌شده در تقویم) تاریخ از همان شروع می‌شود. */
    fun openNewForm(dueEpochDay: Long? = null) {
        _form.value = DueFormLogic.newForm(dueEpochDay ?: Clock.todayEpochDay(), _unit.value)
    }

    fun openEditForm(due: DueEntity) {
        _form.value = DueFormLogic.fromEntity(due, _unit.value)
    }

    fun closeForm() {
        _form.value = null
    }

    fun updateForm(transform: (DueFormState) -> DueFormState) {
        _form.update { current -> current?.let(transform) }
    }

    fun changeType(type: DueType) = updateForm { DueFormLogic.changeType(it, type) }

    fun applyTemplate(template: DueTemplate) = updateForm { DueFormLogic.applyTemplate(it, template) }

    /** اگر فرم نامعتبر باشد فقط خطاها را نشان می‌دهد؛ وگرنه ذخیره و بسته می‌شود. */
    fun submitForm() {
        val current = _form.value ?: return
        val marked = current.copy(attempted = true)
        val entity = DueFormLogic.toEntity(marked, System.currentTimeMillis())
        if (entity == null) {
            _form.value = marked
            return
        }
        viewModelScope.launch {
            if (entity.id == 0L) repository.add(entity) else repository.update(entity)
            _form.value = null
            onDuesChanged()
        }
    }

    fun deleteFromForm() {
        val id = _form.value?.id ?: return
        if (id == 0L) {
            _form.value = null
            return
        }
        viewModelScope.launch {
            repository.getById(id)?.let { repository.delete(it) }
            settings.clearSnooze(id)
            _form.value = null
            onDuesChanged()
        }
    }

    fun markPaid(due: DueEntity) {
        viewModelScope.launch {
            repository.update(DueLogic.markPaid(due, System.currentTimeMillis()))
            settings.clearSnooze(due.id)
            onDuesChanged()
        }
    }
}

class DueViewModelFactory(
    private val repository: DueRepository,
    private val settings: SettingsStore,
    private val onDuesChanged: () -> Unit
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        DueViewModel(repository, settings, onDuesChanged) as T
}
