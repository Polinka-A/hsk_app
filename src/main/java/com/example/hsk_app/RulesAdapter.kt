package com.example.hsk_app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hsk_app.data.Rule
import com.example.hsk_app.databinding.ItemRuleBinding

class RulesAdapter(
    private val rules: List<Rule>,
    private val onClick: (Rule) -> Unit
) : RecyclerView.Adapter<RulesAdapter.RuleViewHolder>() {

    inner class RuleViewHolder(val binding: ItemRuleBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(rule: Rule) {
            binding.tvRuleTitle.text = rule.title
            binding.root.setOnClickListener { onClick(rule) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RuleViewHolder {
        val binding = ItemRuleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RuleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RuleViewHolder, position: Int) {
        holder.bind(rules[position])
    }

    override fun getItemCount() = rules.size
}