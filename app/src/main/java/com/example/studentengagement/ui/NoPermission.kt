package com.example.studentengagement.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.studentengagement.MainActivity
import com.example.studentengagement.databinding.FragmentNoPermissionBinding

class NoPermission() : Fragment() {

    private val activity: MainActivity by lazy {
        getActivity() as MainActivity
    }

    private lateinit var binding: FragmentNoPermissionBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentNoPermissionBinding.inflate(inflater, container, false)
        binding.permissionBtn.setOnClickListener(onPermissionButtonClick)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


    }

    private val onPermissionButtonClick = View.OnClickListener {
        activity.cameraPermission.askOrCheckPermission()
    }

}