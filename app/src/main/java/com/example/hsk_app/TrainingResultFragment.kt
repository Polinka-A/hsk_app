package com.example.hsk_app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.hsk_app.databinding.FragmentTrainingResultBinding

class TrainingResultFragment : Fragment() {
    private var _binding: FragmentTrainingResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrainingResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Получаем данные из аргументов
        val level = arguments?.getInt("hsk_level") ?: 1
        val learned = arguments?.getInt("learned_count") ?: 0
        val repeat = arguments?.getInt("repeat_count") ?: 0
        val total = arguments?.getInt("total_count") ?: 20

        // Считаем процент
        val percent = if (total > 0) (learned * 100) / total else 0

        // Отображаем
        binding.tvResultLevel.text = "Уровень: HSK $level"
        binding.tvResultTotal.text = "Всего слов: $total"
        binding.tvResultLearned.text = "Выучено: $learned"
        binding.tvResultRepeat.text = "На повторение: $repeat"
        binding.tvResultPercent.text = "Результат: $percent%"

        // Кнопка "К уровням"
        binding.btnBackToLevels.setOnClickListener {
            findNavController().navigate(R.id.action_result_to_home)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}