package com.example.hsk_app

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.hsk_app.databinding.FragmentProgressBinding
import kotlinx.coroutines.launch

class ProgressFragment : Fragment() {
    private var _binding: FragmentProgressBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val level = arguments?.getInt("hsk_level") ?: 1
        binding.tvProgressTitle.text = "Прогресс"

        // Получаем логин текущего пользователя
        val authPrefs = requireContext().getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        val currentUser = authPrefs.getString("current_user", "default") ?: "default"

        // Получаем базу данных
        val app = requireActivity().application as App
        val dao = app.database.wordDao()

        // Функция для обновления данных на экране
        fun updateProgress() {
            viewLifecycleOwner.lifecycleScope.launch {
                val learned = dao.getLearnedCount(level, currentUser)
                val total = dao.getTotalCount(level, currentUser)
                val remaining = total - learned

                binding.tvLevelInfo.text = "Уровень: HSK $level"
                binding.tvLearnedInfo.text = "Выучено слов: $learned/$total"
                binding.tvRemainingInfo.text = "Осталось: $remaining"
                binding.tvRepeatCount.text = "0"
            }
        }

        // Загружаем прогресс при открытии
        updateProgress()

        // Кнопка "Назад"
        binding.btnBackToMenu.setOnClickListener {
            findNavController().navigateUp()
        }

        // Кнопка "Сбросить прогресс"
        binding.btnResetProgress.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                dao.resetLevelProgress(level, currentUser) // Сбрасываем для пользователя
                updateProgress() // Обновляем экран
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}