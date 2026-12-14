package com.example.hsk_app

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hsk_app.data.Word
import com.example.hsk_app.databinding.FragmentManageWordsBinding
import kotlinx.coroutines.launch

class ManageWordsFragment : Fragment() {
    private var _binding: FragmentManageWordsBinding? = null
    private val binding get() = _binding!!

    private var level: Int = 1
    private lateinit var adapter: ManageWordsAdapter
    private lateinit var currentUser: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentManageWordsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        level = arguments?.getInt("hsk_level") ?: 1

        val app = requireActivity().application as App
        val dao = app.database.wordDao()

        // Получаем логин пользователя
        val authPrefs = requireContext().getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        currentUser = authPrefs.getString("current_user", "default") ?: "default"

        // Загружаем слова для ЭТОГО пользователя
        viewLifecycleOwner.lifecycleScope.launch {
            val words = dao.getAllWordsByLevel(level, currentUser)
            adapter = ManageWordsAdapter(words, onEdit = { showEditDialog(it) }, onDelete = { showDeleteDialog(it) })
            binding.rvManageWords.layoutManager = LinearLayoutManager(requireContext())
            binding.rvManageWords.adapter = adapter
        }
    }

    private fun showEditDialog(word: Word) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Редактировать слово")
        val layout = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(32, 16, 32, 16)
        }
        val etChinese = android.widget.EditText(requireContext()).apply { setText(word.chinese) }
        val etPinyin = android.widget.EditText(requireContext()).apply { setText(word.pinyin) }
        val etTranslation = android.widget.EditText(requireContext()).apply { setText(word.translation) }
        layout.addView(etChinese); layout.addView(etPinyin); layout.addView(etTranslation)
        builder.setView(layout)

        builder.setPositiveButton("Сохранить") { _, _ ->
            val updatedWord = word.copy(
                chinese = etChinese.text.toString(),
                pinyin = etPinyin.text.toString(),
                translation = etTranslation.text.toString()
            )
            viewLifecycleOwner.lifecycleScope.launch {
                val app = requireActivity().application as App
                app.database.wordDao().updateWord(updatedWord)
                refreshList()
            }
        }
        builder.setNegativeButton("Отмена", null)
        builder.show()
    }

    private fun showDeleteDialog(word: Word) {
        AlertDialog.Builder(requireContext())
            .setTitle("Удалить слово?")
            .setMessage("Вы уверены, что хотите удалить '${word.chinese}'?")
            .setPositiveButton("Да") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val app = requireActivity().application as App
                    app.database.wordDao().deleteWord(word.id)
                    refreshList()
                }
            }
            .setNegativeButton("Нет", null)
            .show()
    }

    private fun refreshList() {
        viewLifecycleOwner.lifecycleScope.launch {
            val app = requireActivity().application as App
            val words = app.database.wordDao().getAllWordsByLevel(level, currentUser)
            adapter.updateList(words)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}