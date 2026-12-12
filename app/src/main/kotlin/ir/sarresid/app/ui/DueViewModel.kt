package ir.sarresid.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ir.sarresid.app.core.Clock
import ir.sarresid.app.core.DueFormLogic
import ir.sarresid.app.core.DueFormState
import ir.sarresid.app.core.DueLogic
import ir.sarresid.app.core.DueTemplate
import ir.sarresid.app.core.LockPolicy
import ir.sarresid.app.core.MoneyUnit
import ir.sarresid.app.core.PinHasher
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueRepository
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.SettingsStore
import ir.sarresid.app.data.UiSettings
import ir.sarresid.app.data.readUiSettings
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

    private val _ui = MutableStateFlow(settings.readUiSettings())
    /** تنظیمات ظاهر و امنیت (تم، مخفی‌کردن مبلغ، قفل...). */
    val ui: StateFlow<UiSettings> = _ui.asStateFlow()

    private val _locked = MutableStateFlow(settings.isLockEnabled())
    /** true یعنی صفحه‌ی قفل باید نشان داده شود. با شروع تازه‌ی برنامه، اگر قفل روشن باشد قفل است. */
    val locked: StateFlow<Boolean> = _locked.asStateFlow()

    private var lastLeftAtMillis: Long? = null

    private val _form = MutableStateFlow<DueFormState?>(null)
    /** null یعنی فرم بسته است. */
    val form: StateFlow<DueFormState?> = _form.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeActive().collect { list -> _dues.value = list }
        }
    }

    // ----- ظاهر و حریم خصوصی -----

    fun setTheme(themeId: String) {
        settings.setThemeId(themeId)
        _ui.value = settings.readUiSettings()
    }

    fun setHideAmounts(hide: Boolean) {
        settings.setHideAmounts(hide)
        _ui.value = settings.readUiSettings()
    }

    fun setBlockScreenshots(block: Boolean) {
        settings.setBlockScreenshots(block)
        _ui.value = settings.readUiSettings()
    }

    // ----- قفل برنامه -----

    /** پین جدید (۴ تا ۸ رقم لاتین) را ذخیره و قفل را روشن می‌کند. اگر پین نامعتبر باشد false. */
    fun enablePin(pin: String): Boolean {
        if (!PinHasher.isValidPin(pin)) return false
        val salt = PinHasher.newSalt()
        settings.savePin(PinHasher.hash(pin, salt), salt, pin.length)
        _ui.value = settings.readUiSettings()
        return true
    }

    fun disableLock() {
        settings.clearPin()
        _ui.value = settings.readUiSettings()
        _locked.value = false
    }

    /** بررسی پین فعلی بدون اثر روی شمارنده‌ی حدس‌های اشتباه (برای خاموش‌کردن یا عوض‌کردن پین). */
    fun checkPin(pin: String): Boolean =
        PinHasher.verify(pin, settings.getPinSalt(), settings.getPinHash())

    fun setBiometricEnabled(enabled: Boolean) {
        settings.setBiometricEnabled(enabled)
        _ui.value = settings.readUiSettings()
    }

    fun setLockTimeoutSeconds(seconds: Int) {
        settings.setLockTimeoutSeconds(seconds)
        _ui.value = settings.readUiSettings()
    }

    /** ثانیه‌های باقی‌مانده از انتظار بعد از پین اشتباه؛ ۰ یعنی آزاد. */
    fun lockoutRemainingSeconds(nowMillis: Long = System.currentTimeMillis()): Int {
        val remaining = LockPolicy.remainingLockoutMillis(
            settings.getFailedPinCount(), settings.getLastFailAtMillis(), nowMillis
        )
        return ((remaining + 999L) / 1000L).toInt()
    }

    /** نتیجه‌ی وارد کردن پین در صفحه‌ی قفل. */
    fun tryUnlock(pin: String, nowMillis: Long = System.currentTimeMillis()): UnlockResult {
        val wait = lockoutRemainingSeconds(nowMillis)
        if (wait > 0) return UnlockResult(false, wait)
        if (checkPin(pin)) {
            settings.resetFailedPins()
            _locked.value = false
            return UnlockResult(true, 0)
        }
        settings.recordFailedPin(nowMillis)
        return UnlockResult(false, lockoutRemainingSeconds(nowMillis))
    }

    /** بعد از موفقیت اثر انگشت. */
    fun unlockWithBiometric() {
        settings.resetFailedPins()
        _locked.value = false
    }

    /** وقتی کاربر از برنامه بیرون می‌رود (نه چرخش صفحه). */
    fun onAppLeft(nowMillis: Long) {
        lastLeftAtMillis = nowMillis
    }

    /** وقتی کاربر به برنامه برمی‌گردد: اگر مدت دوری از حد گذشته باشد قفل می‌شود. */
    fun onAppReturned(nowMillis: Long) {
        val s = _ui.value
        if (LockPolicy.shouldLock(s.lockEnabled, lastLeftAtMillis, nowMillis, s.lockTimeoutSeconds)) {
            _locked.value = true
        }
        lastLeftAtMillis = null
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

/** نتیجه‌ی وارد کردن پین: موفق، یا اگر نه، چند ثانیه باید صبر کند (۰ یعنی فقط اشتباه بود). */
data class UnlockResult(val success: Boolean, val waitSeconds: Int)
