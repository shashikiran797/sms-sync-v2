package com.example.smssyncv2

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.smssyncv2.data.AppDatabase
import com.example.smssyncv2.data.SmsLog
import com.example.smssyncv2.data.SmsLogDao
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val smsLogDao: SmsLogDao = AppDatabase.getDatabase(application).smsLogDao()

    val smsLogs: LiveData<List<SmsLog>> = smsLogDao.getSmsLogs().asLiveData()

    fun updateSmsLog(smsLog: SmsLog) = viewModelScope.launch {
        smsLogDao.updateSmsLog(smsLog)
    }
}