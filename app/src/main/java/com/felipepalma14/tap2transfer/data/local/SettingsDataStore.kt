package com.felipepalma14.tap2transfer.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsDataStore @Inject constructor(
    context: Context
) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _isSenderMode = MutableStateFlow(getBoolean(KEY_SENDER_MODE, true))
    val isSenderMode: Flow<Boolean> = _isSenderMode.asStateFlow()

    private val _amount = MutableStateFlow(getFloat(KEY_AMOUNT, 0f).toDouble())
    val amount: Flow<Double> = _amount.asStateFlow()

    private val _agency = MutableStateFlow(getString(KEY_AGENCY, ""))
    val agency: Flow<String> = _agency.asStateFlow()

    private val _account = MutableStateFlow(getString(KEY_ACCOUNT, ""))
    val account: Flow<String> = _account.asStateFlow()

    private val _holderName = MutableStateFlow(getString(KEY_HOLDER_NAME, ""))
    val holderName: Flow<String> = _holderName.asStateFlow()

    fun setSenderMode(isSender: Boolean) {
        putBoolean(KEY_SENDER_MODE, isSender)
        _isSenderMode.value = isSender
    }

    fun setAmount(amount: Double) {
        putFloat(KEY_AMOUNT, amount.toFloat())
        _amount.value = amount
    }

    fun setAgency(agency: String) {
        putString(KEY_AGENCY, agency)
        _agency.value = agency
    }

    fun setAccount(account: String) {
        putString(KEY_ACCOUNT, account)
        _account.value = account
    }

    fun setHolderName(holderName: String) {
        putString(KEY_HOLDER_NAME, holderName)
        _holderName.value = holderName
    }

    private fun getBoolean(key: String, default: Boolean): Boolean =
        prefs.getBoolean(key, default)

    private fun getFloat(key: String, default: Float): Float =
        prefs.getFloat(key, default)

    private fun getString(key: String, default: String): String =
        prefs.getString(key, default) ?: default

    private fun putBoolean(key: String, value: Boolean) =
        prefs.edit().putBoolean(key, value).apply()

    private fun putFloat(key: String, value: Float) =
        prefs.edit().putFloat(key, value).apply()

    private fun putString(key: String, value: String) =
        prefs.edit().putString(key, value).apply()

    companion object {
        private const val KEY_SENDER_MODE = "sender_mode"
        private const val KEY_AMOUNT = "amount"
        private const val KEY_AGENCY = "agency"
        private const val KEY_ACCOUNT = "account"
        private const val KEY_HOLDER_NAME = "holder_name"
    }
}
