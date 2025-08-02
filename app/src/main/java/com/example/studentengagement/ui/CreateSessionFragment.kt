package com.example.studentengagement.ui

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.studentengagement.MainActivity
import com.example.studentengagement.MainActivityViewModel
import com.example.studentengagement.R
import com.example.studentengagement.StudentEngagement
import com.example.studentengagement.databinding.FragmentCreateSessionBinding
import com.example.studentengagement.lib.RetrofitInstance
import com.example.studentengagement.repo.SessionService
import com.example.studentengagement.utils.collectStateFlow
import kotlinx.coroutines.launch
import retrofit2.create
import java.util.Date

class CreateSessionFragment() : Fragment() {

    private val mainActivityViewModel: MainActivityViewModel by activityViewModels<MainActivityViewModel>()
    lateinit var binding: FragmentCreateSessionBinding
    private val args: CreateSessionFragmentArgs by navArgs()
    private val sessionService: SessionService = RetrofitInstance.retrofitService.create()
    private val mainActivity: MainActivity by lazy { requireActivity() as MainActivity }
    private var venueId: Int = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCreateSessionBinding.inflate(layoutInflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val qrString = args.qrData.split("_")

        if (qrString.size == 3 && qrString[2] == "StudentEngagement") {
            binding.venueId.text = "Venue ID: " + qrString[0]
            venueId = qrString[0].toInt()
        } else return

        binding.type.text = "Type : " + qrString[1]
        binding.date.text = "Date : " + Date().toString()

        binding.cancelButton.setOnClickListener {
            findNavController().popBackStack()
        }

        if (mainActivityViewModel.activeSession.value != 0) {
            with(binding.punchInButton) {
                text = "Punch Out"
                setOnClickListener {punchOut(mainActivityViewModel.activeSession.value)}
            }
        } else {
            with(binding.punchInButton) {
                text = "Punch In"
                setOnClickListener {
                    punchIn(StudentEngagement.uid!!, venueId)
                }
            }
        }

    }

    private fun punchOut(id: Int) {
        lifecycleScope.launch {
            try {
                val res = sessionService.closeSession(id)
                val body = res.body()

                when {
                    res.code() == 200 -> {
                        mainActivityViewModel.setActiveSession(0)
                        findNavController().navigate(R.id.action_session_fragment_to_timeline_fragment)
                    }

                    else -> {
                        Toast.makeText(requireContext(), "Punch Out Failed", Toast.LENGTH_SHORT)
                            .show()
                    }
                }

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error While Registering", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun punchIn(uId: Int, vId: Int) {
        lifecycleScope.launch {
            try {
                val res = sessionService.register(uId, vId)


                when {
                    res.code() == 200 -> {
                        val body = res.body() ?: return@launch
                        mainActivityViewModel.setActiveSession(body.id!!)
                        findNavController().navigate(R.id.action_session_fragment_to_timeline_fragment)
                    }

                    res.code() == 500 -> {
                        Toast.makeText(requireContext(), "Internal Server Error", Toast.LENGTH_SHORT)
                            .show()
                        Log.e(CreateSessionFragment::class.simpleName, "punchIn: Internal Server Error")
                    }
                }

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error While Registering", Toast.LENGTH_SHORT).show()
            }
        }
    }

}
