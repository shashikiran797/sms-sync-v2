package com.example.smssyncv2

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smssyncv2.data.AppDatabase
import com.example.smssyncv2.data.SmsLog
import com.example.smssyncv2.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: SmsLogAdapter

    companion object {
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupRecyclerView()
        requestNotificationPermission()

        viewModel.smsLogs.observe(this) {
            adapter.submitList(it)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupRecyclerView() {
        adapter = SmsLogAdapter {
            retryForwarding(it)
        }
        binding.smsLogRecyclerView.adapter = adapter
        binding.smsLogRecyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun requestNotificationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), NOTIFICATION_PERMISSION_REQUEST_CODE)
        }
    }

    private fun retryForwarding(smsLog: SmsLog) {
        val db = AppDatabase.getDatabase(this)
        val notificationHelper = NotificationHelper(this)

        CoroutineScope(Dispatchers.IO).launch {
            val enabledEndpoints = db.endpointDao().getAllEndpoints().first().filter { it.isEnabled }
            var allSuccessful = enabledEndpoints.isNotEmpty()

            for (endpoint in enabledEndpoints) {
                val json = "\"{\\\"text\\\":\\\"SMS from ${smsLog.sender}: ${smsLog.message}\\\"}\""
                val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder().url(endpoint.url).post(body).build()

                try {
                    val response = OkHttpClient().newCall(request).execute()
                    if (!response.isSuccessful) {
                        allSuccessful = false
                        Log.e("MainActivity", "Failed to send to ${endpoint.url}: ${response.message}")
                    }
                } catch (e: Exception) {
                    allSuccessful = false
                    Log.e("MainActivity", "Exception while sending to ${endpoint.url}", e)
                }
            }

            if (allSuccessful) {
                viewModel.updateSmsLog(smsLog.copy(isForwarded = true))
                notificationHelper.showNotification("SMS Forwarded", "Successfully forwarded SMS from ${smsLog.sender}")
            } else {
                notificationHelper.showNotification("SMS Forwarding Failed", "Failed to forward SMS from ${smsLog.sender}")
            }
        }
    }
}