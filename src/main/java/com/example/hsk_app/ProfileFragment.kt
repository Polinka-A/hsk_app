package com.example.hsk_app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.hsk_app.databinding.FragmentProfileBinding
import kotlinx.coroutines.launch
import java.io.File

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    // Лаунчер для выбора фото из галереи
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val authPrefs = requireContext().getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
            val currentUser = authPrefs.getString("current_user", "default") ?: "default"

            val savedFile = saveImageToInternalStorage(uri, currentUser)
            if (savedFile != null) {
                binding.ivAvatar.setImageURI(Uri.fromFile(savedFile))
                val userPrefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                userPrefs.edit().putString("avatar_path_$currentUser", savedFile.absolutePath).apply()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as App
        val dao = app.database.wordDao()

        // Получаем текущего пользователя
        val authPrefs = requireContext().getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        val currentUser = authPrefs.getString("current_user", "default") ?: "default"

        // Устанавливаем имя пользователя
        binding.tvUserName.text = currentUser

        // Считаем общее количество выученных слов ДЛЯ ЭТОГО ПОЛЬЗОВАТЕЛЯ
        viewLifecycleOwner.lifecycleScope.launch {
            var totalLearned = 0
            for (level in 1..5) {
                totalLearned += dao.getLearnedCount(level, currentUser)
            }
            binding.tvUserProgress.text = "Всего выучено слов: $totalLearned"
        }

        // Загружаем аватарку для ЭТОГО пользователя
        val userPrefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val savedPath = userPrefs.getString("avatar_path_$currentUser", null)
        if (savedPath != null) {
            val file = File(savedPath)
            if (file.exists()) {
                binding.ivAvatar.setImageURI(Uri.fromFile(file))
            } else {
                binding.ivAvatar.setImageResource(android.R.drawable.ic_menu_myplaces)
            }
        } else {
            binding.ivAvatar.setImageResource(android.R.drawable.ic_menu_myplaces)
        }

        binding.cardAvatar.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnRemind.setOnClickListener {
            sendNotification()
        }

        binding.btnExport.setOnClickListener {
            exportProgress()
        }
    }

    private fun saveImageToInternalStorage(uri: Uri, user: String): File? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val file = File(requireContext().filesDir, "avatar_$user.jpg")
            val outputStream = java.io.FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Экспорт выученных слов в файл (для текущего пользователя)
    private fun exportProgress() {
        viewLifecycleOwner.lifecycleScope.launch {
            val app = requireActivity().application as App
            val dao = app.database.wordDao()

            val authPrefs = requireContext().getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
            val currentUser = authPrefs.getString("current_user", "default") ?: "default"

            val allLearnedWords = mutableListOf<String>()
            for (level in 1..5) {
                val words = dao.getAllWordsByLevel(level, currentUser).filter { it.isLearned }
                words.forEach { word ->
                    allLearnedWords.add("HSK $level: ${word.chinese} (${word.pinyin}) - ${word.translation}")
                }
            }

            if (allLearnedWords.isEmpty()) {
                Toast.makeText(requireContext(), "Нет выученных слов для экспорта", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val content = "--- МОЙ ПРОГРЕСС В HSK APP ---\n\n" + allLearnedWords.joinToString("\n")

            try {
                val fileName = "hsk_progress_${currentUser}_${System.currentTimeMillis()}.txt"
                val file = File(requireContext().getExternalFilesDir(null), fileName)
                file.writeText(content)

                Toast.makeText(requireContext(), "Экспортировано в: ${file.absolutePath}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка экспорта: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
                return
            }
        }

        val builder = NotificationCompat.Builder(requireContext(), "hsk_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Пора учить китайский!")
            .setContentText("Не забудьте позаниматься сегодня.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        NotificationManagerCompat.from(requireContext()).notify(1, builder.build())
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            sendNotification()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}