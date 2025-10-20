package com.example.smssyncv2

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.example.smssyncv2.data.AppDatabase
import com.example.smssyncv2.data.SmsLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val db = AppDatabase.getDatabase(context)
        val smsLogDao = db.smsLogDao()
        val notificationHelper = NotificationHelper(context)
        notificationHelper.createNotificationChannel()

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val enabledEndpoints = db.endpointDao().getAllEndpoints().first().filter { it.isEnabled }

                for (message in messages) {
                    val sender = message.displayOriginatingAddress ?: "Unknown"
                    val messageBody = message.messageBody ?: ""
                    val timestamp = System.currentTimeMillis()

                    val smsLog = SmsLog(
                        sender = sender,
                        message = messageBody,
                        timestamp = timestamp,
                        isForwarded = false
                    )
                    val smsLogId = smsLogDao.insertSmsLog(smsLog)

                    var allSuccessful = enabledEndpoints.isNotEmpty()
                    for (endpoint in enabledEndpoints) {
                        val json = "\"{\\\"text\\\":\\\"SMS from $sender: $messageBody\\\"}\""
                        val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
                        val request = Request.Builder().url(endpoint.url).post(body).build()

                        try {
                            val response = OkHttpClient().newCall(request).execute()
                            if (!response.isSuccessful) {
                                allSuccessful = false
                                Log.e("SmsReceiver", "Failed to send to ${endpoint.url}: ${response.message}")
                            }
                        } catch (e: Exception) {
                            allSuccessful = false
                            Log.e("SmsReceiver", "Exception while sending to ${endpoint.url}", e)
                        }
                    }

                    if (allSuccessful) {
                        val updatedLog = smsLog.copy(id = smsLogId.toInt(), isForwarded = true)
                        smsLogDao.updateSmsLog(updatedLog)
                        notificationHelper.showNotification("SMS Forwarded", "Successfully forwarded SMS from $sender")
                    } else {
                        notificationHelper.showNotification("SMS Forwarding Failed", "Failed to forward SMS from $sender")
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}