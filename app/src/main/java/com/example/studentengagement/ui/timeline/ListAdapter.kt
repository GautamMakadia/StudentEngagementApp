package com.example.studentengagement.ui.timeline

import android.icu.text.DateFormatSymbols
import android.text.format.DateFormat
import android.text.format.DateUtils
import android.text.style.TtsSpan.DateBuilder
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBindings
import com.example.studentengagement.databinding.ListItemBinding
import com.example.studentengagement.model.Session
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SessionListAdapter() :
    ListAdapter<Session, SessionListAdapter.SessionViewHolder>(SessionDiffCallback()) {

    class SessionViewHolder(val bindings: ListItemBinding) :
        RecyclerView.ViewHolder(bindings.root) {
        fun bind(session: Session) {



            bindings.venueId.text = "Venue : " + session.venueId!!
            bindings.date.text = "Date : " + session.punchInTime!!

            if (session.isActive) {
                bindings.isActive.text = "Active : Yes"
            } else {
                bindings.isActive.text = "Active : No"
            }

            Log.d(
                this::class.simpleName, "" +
                        "bind: {venue_id : ${bindings.venueId}, " +
                        "date: ${bindings.date}," +
                        "active: ${bindings.isActive}}"
            )
        }
    }

    class SessionDiffCallback : DiffUtil.ItemCallback<Session>() {

        override fun areItemsTheSame(oldItem: Session, newItem: Session): Boolean {
            // Assuming each order has a unique identifier (you can modify this based on your data)
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Session, newItem: Session): Boolean {
            // Checks if the content of the order is the same
            return oldItem.id == newItem.id &&
                    (oldItem.venueId == newItem.venueId) &&
                    (oldItem.isActive == newItem.isActive) &&
                    (oldItem.punchInTime == newItem.punchInTime) &&
                    (oldItem.punchOutTime == newItem.punchOutTime)

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val binding = ListItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return SessionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}