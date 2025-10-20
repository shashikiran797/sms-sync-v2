package com.example.smssyncv2

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smssyncv2.data.Endpoint
import com.example.smssyncv2.databinding.ItemEndpointBinding

class EndpointAdapter(
    private val onTestClicked: (Endpoint) -> Unit,
    private val onEnabledChanged: (Endpoint, Boolean) -> Unit,
    private val onEditClicked: (Endpoint) -> Unit
) : ListAdapter<Endpoint, EndpointAdapter.EndpointViewHolder>(EndpointDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EndpointViewHolder {
        val binding = ItemEndpointBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EndpointViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EndpointViewHolder, position: Int) {
        val endpoint = getItem(position)
        holder.bind(endpoint)
    }

    inner class EndpointViewHolder(private val binding: ItemEndpointBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(endpoint: Endpoint) {
            binding.endpointUrl.text = endpoint.url
            binding.enabledSwitch.isChecked = endpoint.isEnabled

            binding.editButton.setOnClickListener {
                onEditClicked(endpoint)
            }

            binding.testButton.setOnClickListener {
                onTestClicked(endpoint)
            }

            binding.enabledSwitch.setOnCheckedChangeListener { _, isChecked ->
                onEnabledChanged(endpoint, isChecked)
            }
        }
    }
}

class EndpointDiffCallback : DiffUtil.ItemCallback<Endpoint>() {
    override fun areItemsTheSame(oldItem: Endpoint, newItem: Endpoint): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Endpoint, newItem: Endpoint): Boolean {
        return oldItem == newItem
    }
}