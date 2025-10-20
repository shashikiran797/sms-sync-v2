package com.example.smssyncv2

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smssyncv2.data.SmsLog
import com.example.smssyncv2.databinding.ItemSmsLogBinding
import java.text.SimpleDateFormat
import java.util.*

class SmsLogAdapter(
    private val onRetryClicked: (SmsLog) -> Unit
) : ListAdapter<SmsLog, SmsLogAdapter.SmsLogViewHolder>(SmsLogDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SmsLogViewHolder {
        val binding = ItemSmsLogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SmsLogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SmsLogViewHolder, position: Int) {
        val smsLog = getItem(position)
        holder.bind(smsLog)
    }

    inner class SmsLogViewHolder(private val binding: ItemSmsLogBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.retryButton.setOnClickListener {
                val smsLog = getItem(adapterPosition)
                onRetryClicked(smsLog)
            }
        }

        fun bind(smsLog: SmsLog) {
            binding.senderTextView.text = "From: ${smsLog.sender}"
            binding.messageTextView.text = smsLog.message
            binding.timestampTextView.text = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(smsLog.timestamp))
            binding.statusImageView.setImageResource(
                if (smsLog.isForwarded) android.R.drawable.checkbox_on_background
                else android.R.drawable.checkbox_off_background
            )
        }
    }
}

class SmsLogDiffCallback : DiffUtil.ItemCallback<SmsLog>() {
    override fun areItemsTheSame(oldItem: SmsLog, newItem: SmsLog): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: SmsLog, newItem: SmsLog): Boolean {
        return oldItem == newItem
    }
}