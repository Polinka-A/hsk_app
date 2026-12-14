package com.example.hsk_app

import com.example.hsk_app.data.Word
import com.example.hsk_app.data.WordDao
import com.example.hsk_app.ui.training.TrainingViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TrainingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var wordDao: WordDao
    private lateinit var viewModel: TrainingViewModel
    private val testUser = "testUser" // Тестовый пользователь

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        wordDao = mockk(relaxed = true)
        viewModel = TrainingViewModel(wordDao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when onKnowClicked, word is marked as learned`() = runTest {
        val testWord = Word(id = 1, chinese = "你好", pinyin = "nǐ hǎo", translation = "Привет", level = 1, userLogin = testUser)
        coEvery { wordDao.getWordsForTraining(1, testUser) } returns listOf(testWord)

        viewModel.loadWords(1, testUser)
        advanceUntilIdle()

        viewModel.onKnowClicked()
        advanceUntilIdle()

        coVerify { wordDao.markAsLearned(1) }
        assertEquals(1, viewModel.learnedCount)
    }

    @Test
    fun `when onRepeatClicked, repeatCount increases`() = runTest {
        val testWord = Word(id = 2, chinese = "谢谢", pinyin = "xiè xie", translation = "Спасибо", level = 1, userLogin = testUser)
        coEvery { wordDao.getWordsForTraining(1, testUser) } returns listOf(testWord)

        viewModel.loadWords(1, testUser)
        advanceUntilIdle()

        viewModel.onRepeatClicked()
        advanceUntilIdle()

        assertEquals(1, viewModel.repeatCount)
        coVerify(exactly = 0) { wordDao.markAsLearned(any()) }
    }
}