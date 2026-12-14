package com.example.hsk_app.ui.training

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.hsk_app.App
import com.example.hsk_app.R
import com.example.hsk_app.data.Word
import com.example.hsk_app.databinding.FragmentTrainingBinding
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TrainingFragment : Fragment() {

    private var _binding: FragmentTrainingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TrainingViewModel by viewModels {
        val app = requireActivity().application as App
        TrainingViewModelFactory(app.database.wordDao())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrainingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val level = arguments?.getInt("hsk_level") ?: 1
        requireActivity().title = "HSK $level"

        // Получаем логин текущего пользователя
        val authPrefs = requireContext().getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        val currentUser = authPrefs.getString("current_user", "default") ?: "default"

        // Передаем логин в ViewModel
        viewModel.loadWords(level, currentUser)

        // Подписка на слова
        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.words, viewModel.currentIndex) { words, index ->
                Pair(words, index)
            }.collect { (words, index) ->
                if (words.isNotEmpty() && index < words.size) {
                    val currentWord = words[index]
                    binding.tvChinese.text = currentWord.chinese
                    binding.tvPinyin.text = currentWord.pinyin
                    binding.tvTranslation.text = currentWord.translation
                    binding.progressBar.progress = index + 1
                }
            }
        }

        // Подписка на завершение
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isFinished.collectLatest { finished ->
                if (finished) {
                    val bundle = Bundle().apply {
                        putInt("hsk_level", level)
                        putInt("learned_count", viewModel.learnedCount)
                        putInt("repeat_count", viewModel.repeatCount)
                        putInt("total_count", viewModel.words.value.size)
                    }
                    findNavController().navigate(R.id.action_training_to_result, bundle)
                }
            }
        }

        // Подписка на пустоту
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isEmpty.collectLatest { isEmpty ->
                if (isEmpty) {
                    binding.tvChinese.text = "Вы выучили все слова!"
                    binding.tvPinyin.text = ""
                    binding.tvTranslation.text = "Нажмите «Сбросить прогресс» в меню прогресса, чтобы начать заново."
                    binding.tvTranslation.visibility = View.VISIBLE
                    binding.btnShowTranslation.visibility = View.GONE
                    binding.layoutActions.visibility = View.GONE
                }
            }
        }

        // Кнопки
        binding.btnShowTranslation.setOnClickListener {
            binding.tvTranslation.visibility = View.VISIBLE
            binding.btnShowTranslation.visibility = View.GONE
            binding.layoutActions.visibility = View.VISIBLE
        }

        binding.btnKnow.setOnClickListener {
            viewModel.onKnowClicked()
            resetCard()
        }

        binding.btnRepeat.setOnClickListener {
            viewModel.onRepeatClicked()
            resetCard()
        }

        // Кнопка "Добавить слово"
        binding.btnAddWord.setOnClickListener {
            showAddWordDialog(level, currentUser)
        }

        // Кнопка "Управление словами"
        binding.btnManageWords.setOnClickListener {
            val bundle = Bundle().apply { putInt("hsk_level", level) }
            findNavController().navigate(R.id.action_training_to_manage, bundle)
        }
    }

    // Диалог добавления слова
    private fun showAddWordDialog(level: Int, currentUser: String) {
        val builder = android.app.AlertDialog.Builder(requireContext())
        builder.setTitle("Добавить новое слово")

        val layout = android.widget.LinearLayout(requireContext())
        layout.orientation = android.widget.LinearLayout.VERTICAL
        layout.setPadding(32, 16, 32, 16)

        val etChinese = android.widget.EditText(requireContext()).apply { hint = "Иероглиф" }
        val etPinyin = android.widget.EditText(requireContext()).apply { hint = "Пиньинь" }
        val etTranslation = android.widget.EditText(requireContext()).apply { hint = "Перевод" }

        layout.addView(etChinese)
        layout.addView(etPinyin)
        layout.addView(etTranslation)
        builder.setView(layout)

        builder.setPositiveButton("Сохранить") { _, _ ->
            val chinese = etChinese.text.toString()
            val pinyin = etPinyin.text.toString()
            val translation = etTranslation.text.toString()

            if (chinese.isNotEmpty() && translation.isNotEmpty()) {
                val newWord = Word(
                    chinese = chinese,
                    pinyin = pinyin,
                    translation = translation,
                    level = level,
                    userLogin = currentUser // <-- ПРИВЯЗКА К ПОЛЬЗОВАТЕЛЮ
                )
                viewLifecycleOwner.lifecycleScope.launch {
                    val app = requireActivity().application as App
                    app.database.wordDao().insertWord(newWord)
                    viewModel.loadWords(level, currentUser) // Перезагружаем слова
                }
            }
        }
        builder.setNegativeButton("Отмена", null)
        builder.show()
    }

    private fun resetCard() {
        binding.tvTranslation.visibility = View.GONE
        binding.btnShowTranslation.visibility = View.VISIBLE
        binding.layoutActions.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}