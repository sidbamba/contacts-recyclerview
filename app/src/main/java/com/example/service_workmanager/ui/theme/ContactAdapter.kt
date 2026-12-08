package com.example.service_workmanager.ui.theme

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.service_workmanager.databinding.ItemContentBinding
import com.example.service_workmanager.repository.Contacts

class ContactAdapter: ListAdapter<Contacts, ContactAdapter.ContactViewHolder>(Diff){
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ContactViewHolder {
        val binding = ItemContentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ContactViewHolder,
        position: Int
    ) {
        val contacts = getItem(position)
        holder.binding.tvName.text = contacts.name
        holder.binding.tvNumber.text = contacts.name
    }

    class ContactViewHolder(val binding: ItemContentBinding): RecyclerView.ViewHolder(binding.root)

    object Diff: DiffUtil.ItemCallback<Contacts>() {
        override fun areItemsTheSame(
            oldItem: Contacts,
            newItem: Contacts
        ) = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: Contacts,
            newItem: Contacts
        ) = oldItem == newItem

    }

}