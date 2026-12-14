package com.example.hsk_app

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.hsk_app.databinding.FragmentLoginBinding
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

        // Кнопка "Войти"
        binding.btnLogin.setOnClickListener {
            val login = binding.etLogin.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val savedPassword = prefs.getString("pass_$login", null)
            if (savedPassword == password) {
                prefs.edit().putString("current_user", login).apply()
                findNavController().navigate(R.id.action_login_to_home)
            } else {
                Toast.makeText(requireContext(), "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
            }
        }

        // Кнопка "Зарегистрироваться"
        binding.btnRegister.setOnClickListener {
            val login = binding.etLogin.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (prefs.getString("pass_$login", null) != null) {
                Toast.makeText(requireContext(), "Этот логин уже занят", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.edit().putString("pass_$login", password).apply()
            prefs.edit().putString("current_user", login).apply()

            // КОПИРУЕМ СЛОВА ДЛЯ НОВОГО ПОЛЬЗОВАТЕЛЯ
            viewLifecycleOwner.lifecycleScope.launch {
                val app = requireActivity().application as App
                val dao = app.database.wordDao()
                val wordsToCopy = mutableListOf<com.example.hsk_app.data.Word>()
                for (lvl in 1..5) {
                    val words = dao.getAllWordsByLevel(lvl, "default")
                    words.forEach { word ->
                        wordsToCopy.add(word.copy(id = 0, userLogin = login, isLearned = false))
                    }
                }
                dao.insertWords(wordsToCopy)

                Toast.makeText(requireContext(), "Регистрация успешна!", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_login_to_home)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}