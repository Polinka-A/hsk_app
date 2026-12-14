package com.example.hsk_app

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hsk_app.data.Rule
import com.example.hsk_app.databinding.FragmentRulesBinding
import kotlinx.coroutines.launch

class RulesFragment : Fragment() {
    private var _binding: FragmentRulesBinding? = null
    private val binding get() = _binding!!

    private var allRules: List<Rule> = emptyList()
    private lateinit var adapter: RulesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRulesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val level = arguments?.getInt("hsk_level") ?: 1
        binding.tvRulesTitle.text = "Правила HSK $level"

        val app = requireActivity().application as App
        val dao = app.database.ruleDao()

        viewLifecycleOwner.lifecycleScope.launch {
            allRules = dao.getRulesByLevel(level)

            // Настраиваем адаптер
            adapter = RulesAdapter(allRules) { selectedRule ->
                val bundle = Bundle().apply {
                    putString("rule_title", selectedRule.title)
                    putString("rule_explanation", selectedRule.explanation)
                    putString("rule_example", selectedRule.example)
                }
                findNavController().navigate(R.id.action_rules_to_detail, bundle)
            }
            binding.rvRules.layoutManager = LinearLayoutManager(requireContext())
            binding.rvRules.adapter = adapter
        }

        // Настраиваем поиск
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterRules(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterRules(query: String) {
        val filtered = if (query.isEmpty()) {
            allRules
        } else {
            allRules.filter { it.title.contains(query, ignoreCase = true) }
        }
        adapter = RulesAdapter(filtered) { selectedRule ->
            val bundle = Bundle().apply {
                putString("rule_title", selectedRule.title)
                putString("rule_explanation", selectedRule.explanation)
                putString("rule_example", selectedRule.example)
            }
            findNavController().navigate(R.id.action_rules_to_detail, bundle)
        }
        binding.rvRules.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}