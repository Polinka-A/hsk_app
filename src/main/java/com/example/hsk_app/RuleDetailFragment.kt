package com.example.hsk_app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.hsk_app.databinding.FragmentRuleDetailBinding

class RuleDetailFragment : Fragment() {
    private var _binding: FragmentRuleDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRuleDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Получаем данные из аргументов
        val title = arguments?.getString("rule_title") ?: ""
        val explanation = arguments?.getString("rule_explanation") ?: ""
        val example = arguments?.getString("rule_example") ?: ""

        // Отображаем
        binding.tvDetailTitle.text = title
        binding.tvDetailExplanation.text = explanation
        binding.tvDetailExample.text = example
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}