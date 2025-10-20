package com.example.smssyncv2

import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smssyncv2.data.Endpoint
import com.example.smssyncv2.databinding.ActivitySettingsBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var viewModel: SettingsViewModel
    private lateinit var adapter: EndpointAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel = ViewModelProvider(this)[SettingsViewModel::class.java]

        setupRecyclerView()

        viewModel.allEndpoints.observe(this) {
            adapter.submitList(it)
        }

        binding.addEndpointButton.setOnClickListener {
            showAddEditEndpointDialog(null)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun setupRecyclerView() {
        adapter = EndpointAdapter(
            onTestClicked = { endpoint -> sendTestMessage(endpoint) },
            onEnabledChanged = { endpoint, isEnabled ->
                viewModel.update(endpoint.copy(isEnabled = isEnabled))
            },
            onEditClicked = { endpoint -> showAddEditEndpointDialog(endpoint) }
        )
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val endpoint = adapter.currentList[position]
                viewModel.delete(endpoint.id)
            }
        })
        itemTouchHelper.attachToRecyclerView(binding.recyclerView)
    }

    private fun showAddEditEndpointDialog(endpoint: Endpoint?) {
        val editText = EditText(this)
        editText.hint = getString(R.string.http_endpoint_url)
        endpoint?.let { editText.setText(it.url) }

        AlertDialog.Builder(this)
            .setTitle(if (endpoint == null) R.string.add_endpoint else R.string.edit_endpoint)
            .setView(editText)
            .setPositiveButton(if (endpoint == null) R.string.add else R.string.save) { _, _ ->
                val url = editText.text.toString()
                if (url.isNotEmpty()) {
                    if (endpoint == null) {
                        viewModel.insert(Endpoint(url = url))
                    } else {
                        viewModel.update(endpoint.copy(url = url))
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun sendTestMessage(endpoint: Endpoint) {
        val json = "\"{\\\"text\\\":\\\"This is a test message from SMS Sync V2.\\\"}\""
        val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url(endpoint.url)
            .post(body)
            .build()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = OkHttpClient().newCall(request).execute()
                val responseBody = response.body?.string()
                showSnackbar("Test message sent to ${endpoint.url}. Response: $responseBody")
                print(responseBody)
            } catch (e: Exception) {
                showSnackbar("Failed to send test message to ${endpoint.url}. Error: ${e.message}")
            }
        }

        val curlCommand = "curl -X POST -H 'Content-type: application/json' --data '$json' ${endpoint.url}"
        print(curlCommand)
        showSnackbar(curlCommand)
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }
}