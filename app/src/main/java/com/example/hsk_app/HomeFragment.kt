package com.example.hsk_app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.hsk_app.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Переходим на тренажер, передавая уровень через Bundle
        binding.btnLevel1.setOnClickListener { navigateToTraining(1) }
        binding.btnLevel2.setOnClickListener { navigateToTraining(2) }
        binding.btnLevel3.setOnClickListener { navigateToTraining(3) }
        binding.btnLevel4.setOnClickListener { navigateToTraining(4) }
        binding.btnLevel5.setOnClickListener { navigateToTraining(5) }
    }

    private fun navigateToTraining(level: Int) {
        val bundle = Bundle().apply { putInt("hsk_level", level) }
        findNavController().navigate(R.id.action_home_to_levelMenu, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}