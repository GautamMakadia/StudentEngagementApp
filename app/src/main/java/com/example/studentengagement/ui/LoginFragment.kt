package com.example.studentengagement.ui

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.studentengagement.MainActivityViewModel
import com.example.studentengagement.StudentEngagement
import com.example.studentengagement.databinding.FragmentLoginBinding
import com.example.studentengagement.lib.RetrofitInstance
import com.example.studentengagement.local_db.User
import com.example.studentengagement.local_db.Database
import com.example.studentengagement.repo.AuthService
import kotlinx.coroutines.launch
import retrofit2.create


class LoginFragment : Fragment() {

    private val authService: AuthService = RetrofitInstance.retrofitService.create()
    private val mainActivityViewModel: MainActivityViewModel by activityViewModels()
    private lateinit var binding: FragmentLoginBinding
    private val mContext: Context by lazy {
        requireContext()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        with(binding) {
            idEdit.addTextChangedListener(loginWatcher)
            passwordEdit.addTextChangedListener(loginWatcher)

            loginButton.setOnClickListener {

                handleLogin(
                    idEdit.text.toString().toInt(),
                    passwordEdit.text.toString(),
                )
            }
        }
    }

    private fun handleLogin(
        id: Int,
        password: String,
        onSuccess: () -> Unit = {},
        onError: () -> Unit = {},
        onComplete: () -> Unit = {}
    ) {
        lifecycleScope.launch {
            Log.d(this::javaClass.name, "handleLogin: initiate login request")

            try {
                val res = authService.login(id, password)
                val body = res.body()

                when {
                    res.code() == 200 -> {
                        Toast.makeText(mContext, "Login Successful", Toast.LENGTH_SHORT).show()
                        onSuccess()

                        if (body == null) return@launch

                        binding.message.text = body.let { it.id.toString() }

                        StudentEngagement.setUser(body.id!!)

                        mainActivityViewModel.setTag("main")
                    }

                    res.code() == 404 -> {
                        binding.message.text = "Invalid User Id"
                    }

                    res.code() == 401 -> {
                        binding.message.text = "Password Is Incorrect"
                    }

                    res.code() == 500 -> {
                        binding.message.text = "Api Service Not Responding"
                    }
                }

                onComplete()
                Log.d(this::javaClass.name, "handleLogin: completed")
            } catch (e: Exception) {
                binding.message.text = "Can't Connect to Backend"
            }
        }
    }

    private val loginWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            with(binding) {
                loginButton.isEnabled =
                    (idEdit.text.toString().isNotEmpty()
                            && passwordEdit.toString().isNotEmpty())
            }
        }

        override fun afterTextChanged(s: Editable?) {}

    }
}