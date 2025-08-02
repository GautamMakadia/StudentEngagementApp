package com.example.studentengagement.ui.timeline

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.LifecycleObserver
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studentengagement.databinding.FragmentTimelineBinding
import com.example.studentengagement.model.Session
import com.example.studentengagement.utils.collectStateFlow
import com.example.studentengagement.utils.createDate
import com.google.android.material.datepicker.MaterialDatePicker

class TimelineFragment : Fragment(), LifecycleObserver {

    lateinit var binding: FragmentTimelineBinding
    val timeLineFragmentViewModel: TimeLineFragmentViewModel by viewModels()
    lateinit var sessionListAdapter: SessionListAdapter
    var currentDate = MaterialDatePicker.todayInUtcMilliseconds()

    val datePicker = MaterialDatePicker.Builder.datePicker()
        .setTitleText("Select Date")
        .setSelection(currentDate)
        .build()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i(this::class.simpleName, "onCreate: $currentDate")
        collectStateFlow(timeLineFragmentViewModel.session, this::handleSessionListChange)
        timeLineFragmentViewModel.fetchSessions(currentDate)
        datePicker.addOnPositiveButtonClickListener(this::onDateChange)
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentTimelineBinding.inflate(layoutInflater, container, false)
        binding.dateSelector.text = "Select Date: ${currentDate.createDate()}"

        binding.dateSelector.setOnClickListener {
            datePicker.show(parentFragmentManager, "DatePicker")
        }

        sessionListAdapter = SessionListAdapter()
        with(binding.sessionListView) {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = sessionListAdapter
        }

        return binding.root
    }

    fun onDateChange(date: Long) {
        currentDate = date
        Log.i(this::class.simpleName, "onCreate: $currentDate")
        binding.dateSelector.text = "Select Date: ${date.createDate()}"
        timeLineFragmentViewModel.fetchSessions(currentDate)
    }

    fun handleSessionListChange(sessions: List<Session>) {
        if (sessions.isEmpty()) {
            binding.noRecordText.visibility = View.VISIBLE
            binding.sessionListView.visibility = View.INVISIBLE
        } else {
            binding.noRecordText.visibility = View.INVISIBLE
            binding.sessionListView.visibility = View.VISIBLE
        }

        sessionListAdapter.submitList(sessions)
    }
}