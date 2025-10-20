package com.example.smssyncv2

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.smssyncv2.data.AppDatabase
import com.example.smssyncv2.data.Endpoint
import com.example.smssyncv2.data.EndpointDao
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val endpointDao: EndpointDao = AppDatabase.getDatabase(application).endpointDao()

    val allEndpoints: LiveData<List<Endpoint>> = endpointDao.getAllEndpoints().asLiveData()

    fun insert(endpoint: Endpoint) = viewModelScope.launch {
        endpointDao.insertEndpoint(endpoint)
    }

    fun update(endpoint: Endpoint) = viewModelScope.launch {
        endpointDao.updateEndpoint(endpoint)
    }

    fun delete(endpointId: Int) = viewModelScope.launch {
        endpointDao.deleteEndpoint(endpointId)
    }
}