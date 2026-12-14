package com.example.hsk_app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.hsk_app.databinding.FragmentLevelMenuBinding

class LevelMenuFragment : Fragment() {
    private var _binding: FragmentLevelMenuBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLevelMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Получаем уровень из аргументов
        val level = arguments?.getInt("hsk_level") ?: 1
        binding.tvLevelTitle.text = "HSK $level"

        // Переход в тренажер
        binding.btnTraining.setOnClickListener {
            val bundle = Bundle().apply { putInt("hsk_level", level) }
            findNavController().navigate(R.id.action_levelMenu_to_training, bundle)
        }

        // Переход в правила
        binding.btnRules.setOnClickListener {
            val bundle = Bundle().apply { putInt("hsk_level", level) }
            findNavController().navigate(R.id.action_levelMenu_to_rules, bundle)
        }

        // ВОТ ЭТОТ БЛОК ДОБАВЛЕН ДЛЯ ПРОГРЕССА
        binding.btnProgress.setOnClickListener {
            val bundle = Bundle().apply { putInt("hsk_level", level) }
            findNavController().navigate(R.id.action_levelMenu_to_progress, bundle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}