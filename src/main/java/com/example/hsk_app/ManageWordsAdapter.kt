package com.example.hsk_app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hsk_app.data.Word
import com.example.hsk_app.databinding.ItemManageWordBinding

class ManageWordsAdapter(
    private var words: List<Word>,
    private val onEdit: (Word) -> Unit,
    private val onDelete: (Word) -> Unit
) : RecyclerView.Adapter<ManageWordsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemManageWordBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(word: Word) {
            binding.tvWordInfo.text = "${word.chinese} (${word.pinyin}) - ${word.translation}"
            binding.btnEdit.setOnClickListener { onEdit(word) }
            binding.btnDelete.setOnClickListener { onDelete(word) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemManageWordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(words[position])
    }

    override fun getItemCount() = words.size

    fun updateList(newWords: List<Word>) {
        words = newWords
        notifyDataSetChanged()
    }
}