package com.example.contact_app_recycler_view

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.net.Uri

class ContactAdapter(
    private val contactList: MutableList<Contact>,
    private val listener: OnContactActionListener,
    private val isGridLayout: Boolean = false
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    interface OnContactActionListener {
        fun onItemClick(position: Int)
        fun onEditClick(position: Int)
        fun onDeleteClick(position: Int)
        fun onProfilePicClick(position: Int)
    }

    // Linear Layout ViewHolder
    class LinearViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvContactName: TextView = itemView.findViewById(R.id.tvContactName)
        val tvContactPhone: TextView = itemView.findViewById(R.id.tvContactPhone)
        val ivProfilePic: ImageView = itemView.findViewById(R.id.ivProfilePic)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    // Grid Layout ViewHolder
    class GridViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvContactName: TextView = itemView.findViewById(R.id.tvGridContactName)
        val tvContactPhone: TextView = itemView.findViewById(R.id.tvGridContactPhone)
        val ivProfilePic: ImageView = itemView.findViewById(R.id.ivGridProfilePic)
        val btnEdit: Button = itemView.findViewById(R.id.btnGridEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnGridDelete)
    }

    override fun getItemViewType(position: Int): Int {
        return if (isGridLayout) 1 else 0
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == 1) {
            // Grid layout
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.activity_grid_item_contact, parent, false)
            GridViewHolder(view)
        } else {
            // Linear layout
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.activity_item_contact, parent, false)
            LinearViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val currentContact = contactList[position]

        when (holder) {
            is LinearViewHolder -> {
                holder.tvContactName.text = currentContact.name
                holder.tvContactPhone.text = currentContact.phone
                
                if (currentContact.profilePictureUri != null) {
                    holder.ivProfilePic.setImageURI(Uri.parse(currentContact.profilePictureUri))
                } else {
                    holder.ivProfilePic.setImageResource(android.R.drawable.ic_menu_myplaces)
                }

                holder.itemView.setOnClickListener {
                    listener.onItemClick(position)
                }

                holder.btnEdit.setOnClickListener {
                    listener.onEditClick(position)
                }

                holder.btnDelete.setOnClickListener {
                    listener.onDeleteClick(position)
                }
                
                holder.ivProfilePic.setOnClickListener {
                    listener.onProfilePicClick(position)
                }
            }
            is GridViewHolder -> {
                holder.tvContactName.text = currentContact.name
                holder.tvContactPhone.text = currentContact.phone

                if (currentContact.profilePictureUri != null) {
                    holder.ivProfilePic.setImageURI(Uri.parse(currentContact.profilePictureUri))
                } else {
                    holder.ivProfilePic.setImageResource(android.R.drawable.ic_menu_myplaces)
                }

                holder.itemView.setOnClickListener {
                    listener.onItemClick(position)
                }

                holder.btnEdit.setOnClickListener {
                    listener.onEditClick(position)
                }

                holder.btnDelete.setOnClickListener {
                    listener.onDeleteClick(position)
                }

                holder.ivProfilePic.setOnClickListener {
                    listener.onProfilePicClick(position)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return contactList.size
    }
}
