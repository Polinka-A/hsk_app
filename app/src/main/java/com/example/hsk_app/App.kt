package com.example.hsk_app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.hsk_app.data.AppDatabase
import com.example.hsk_app.data.Rule
import com.example.hsk_app.data.Word
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class App : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "hsk_channel",
                "HSK Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Напоминания об учебе"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        // Заполняем базу тестовыми словами при старте
        CoroutineScope(Dispatchers.IO).launch {
            val dao = database.wordDao()
            // Проверяем, есть ли уже слова, чтобы не дублировать
            val count = dao.getTotalCount(1, "default")
            if (count == 0) {
                val testWords = listOf(
                    // HSK 1
                    Word(chinese = "你好", pinyin = "nǐ hǎo", translation = "Привет", level = 1),
                    Word(chinese = "谢谢", pinyin = "xiè xie", translation = "Спасибо", level = 1),
                    Word(chinese = "再见", pinyin = "zài jiàn", translation = "До свидания", level = 1),
                    Word(chinese = "中文", pinyin = "zhōng wén", translation = "Китайский язык", level = 1),
                    Word(chinese = "我", pinyin = "wǒ", translation = "Я", level = 1),
                    Word(chinese = "你", pinyin = "nǐ", translation = "Ты", level = 1),
                    Word(chinese = "他", pinyin = "tā", translation = "Он", level = 1),
                    Word(chinese = "她", pinyin = "tā", translation = "Она", level = 1),
                    Word(chinese = "是", pinyin = "shì", translation = "Быть", level = 1),
                    Word(chinese = "不", pinyin = "bù", translation = "Нет", level = 1),
                    Word(chinese = "好", pinyin = "hǎo", translation = "Хорошо", level = 1),
                    Word(chinese = "人", pinyin = "rén", translation = "Человек", level = 1),
                    Word(chinese = "大", pinyin = "dà", translation = "Большой", level = 1),
                    Word(chinese = "小", pinyin = "xiǎo", translation = "Маленький", level = 1),
                    Word(chinese = "一", pinyin = "yī", translation = "Один", level = 1),
                    Word(chinese = "二", pinyin = "èr", translation = "Два", level = 1),
                    Word(chinese = "三", pinyin = "sān", translation = "Три", level = 1),
                    Word(chinese = "天", pinyin = "tiān", translation = "День", level = 1),
                    Word(chinese = "水", pinyin = "shuǐ", translation = "Вода", level = 1),
                    Word(chinese = "吃", pinyin = "chī", translation = "Есть (кушать)", level = 1),

                    // HSK 2
                    Word(chinese = "旅游", pinyin = "lǚ yóu", translation = "Путешествие", level = 2),
                    Word(chinese = "考试", pinyin = "kǎo shì", translation = "Экзамен", level = 2),
                    Word(chinese = "房间", pinyin = "fáng jiān", translation = "Комната", level = 2),
                    Word(chinese = "朋友", pinyin = "péng you", translation = "Друг", level = 2),
                    Word(chinese = "时间", pinyin = "shí jiān", translation = "Время", level = 2),
                    Word(chinese = "觉得", pinyin = "jué de", translation = "Думать/считать", level = 2),
                    Word(chinese = "喜欢", pinyin = "xǐ huān", translation = "Нравиться", level = 2),
                    Word(chinese = "知道", pinyin = "zhī dào", translation = "Знать", level = 2),
                    Word(chinese = "希望", pinyin = "xī wàng", translation = "Надеяться", level = 2),
                    Word(chinese = "可以", pinyin = "kě yǐ", translation = "Можно", level = 2),
                    Word(chinese = "因为", pinyin = "yīn wèi", translation = "Потому что", level = 2),
                    Word(chinese = "所以", pinyin = "suǒ yǐ", translation = "Поэтому", level = 2),
                    Word(chinese = "但是", pinyin = "dàn shì", translation = "Но", level = 2),
                    Word(chinese = "已经", pinyin = "yǐ jīng", translation = "Уже", level = 2),
                    Word(chinese = "一起", pinyin = "yī qǐ", translation = "Вместе", level = 2),
                    Word(chinese = "准备", pinyin = "zhǔn bèi", translation = "Готовить", level = 2),
                    Word(chinese = "帮助", pinyin = "bāng zhù", translation = "Помогать", level = 2),
                    Word(chinese = "介绍", pinyin = "jiè shào", translation = "Представлять", level = 2),
                    Word(chinese = "希望", pinyin = "xī wàng", translation = "Надеяться", level = 2),
                    Word(chinese = "好像", pinyin = "hǎo xiàng", translation = "Кажется", level = 2),

                    // HSK 3
                    Word(chinese = "环境", pinyin = "huán jìng", translation = "Окружающая среда", level = 3),
                    Word(chinese = "习惯", pinyin = "xí guàn", translation = "Привычка", level = 3),
                    Word(chinese = "健康", pinyin = "jiàn kāng", translation = "Здоровье", level = 3),
                    Word(chinese = "努力", pinyin = "nǔ lì", translation = "Усердно", level = 3),
                    Word(chinese = "认真", pinyin = "rèn zhēn", translation = "Серьезный", level = 3),
                    Word(chinese = "影响", pinyin = "yǐng xiǎng", translation = "Влияние", level = 3),
                    Word(chinese = "解决", pinyin = "jiě jué", translation = "Решать", level = 3),
                    Word(chinese = "发现", pinyin = "fā xiàn", translation = "Обнаружить", level = 3),
                    Word(chinese = "选择", pinyin = "xuǎn zé", translation = "Выбирать", level = 3),
                    Word(chinese = "变化", pinyin = "biàn huà", translation = "Изменение", level = 3),
                    Word(chinese = "社会", pinyin = "shè huì", translation = "Общество", level = 3),
                    Word(chinese = "文化", pinyin = "wén huà", translation = "Культура", level = 3),
                    Word(chinese = "经济", pinyin = "jīng jì", translation = "Экономика", level = 3),
                    Word(chinese = "城市", pinyin = "chéng shì", translation = "Город", level = 3),
                    Word(chinese = "农村", pinyin = "nóng cūn", translation = "Деревня", level = 3),
                    Word(chinese = "重要", pinyin = "zhòng yào", translation = "Важный", level = 3),
                    Word(chinese = "奇怪", pinyin = "qí guài", translation = "Странный", level = 3),
                    Word(chinese = "安全", pinyin = "ān quán", translation = "Безопасный", level = 3),
                    Word(chinese = "照顾", pinyin = "zhào gù", translation = "Заботиться", level = 3),
                    Word(chinese = "相信", pinyin = "xiāng xìn", translation = "Верить", level = 3),

                    //HSK 4
                    Word(chinese = "政策", pinyin = "zhèng cè", translation = "Политика", level = 4),
                    Word(chinese = "法律", pinyin = "fǎ lǜ", translation = "Закон", level = 4),
                    Word(chinese = "责任", pinyin = "zé rèn", translation = "Ответственность", level = 4),
                    Word(chinese = "经验", pinyin = "jīng yàn", translation = "Опыт", level = 4),
                    Word(chinese = "能力", pinyin = "néng lì", translation = "Способность", level = 4),
                    Word(chinese = "机会", pinyin = "jī huì", translation = "Возможность", level = 4),
                    Word(chinese = "计划", pinyin = "jì huà", translation = "План", level = 4),
                    Word(chinese = "目标", pinyin = "mù biāo", translation = "Цель", level = 4),
                    Word(chinese = "结果", pinyin = "jié guǒ", translation = "Результат", level = 4),
                    Word(chinese = "原因", pinyin = "yuán yīn", translation = "Причина", level = 4),
                    Word(chinese = "感情", pinyin = "gǎn qíng", translation = "Чувство", level = 4),
                    Word(chinese = "性格", pinyin = "xìng gé", translation = "Характер", level = 4),
                    Word(chinese = "职业", pinyin = "zhí yè", translation = "Профессия", level = 4),
                    Word(chinese = "工资", pinyin = "gōng zī", translation = "Зарплата", level = 4),
                    Word(chinese = "面试", pinyin = "miàn shì", translation = "Собеседование", level = 4),
                    Word(chinese = "竞争", pinyin = "jìng zhēng", translation = "Конкуренция", level = 4),
                    Word(chinese = "优秀", pinyin = "yōu xiù", translation = "Отличный", level = 4),
                    Word(chinese = "复杂", pinyin = "fù zá", translation = "Сложный", level = 4),
                    Word(chinese = "简单", pinyin = "jiǎn dān", translation = "Простой", level = 4),
                    Word(chinese = "成功", pinyin = "chéng gōng", translation = "Успех", level = 4),

                    //HSK 5
                    Word(chinese = "设计", pinyin = "shè jì", translation = "Дизайн", level = 5),
                    Word(chinese = "创新", pinyin = "chuàng xīn", translation = "Инновация", level = 5),
                    Word(chinese = "科技", pinyin = "kē jì", translation = "Технологии", level = 5),
                    Word(chinese = "发展", pinyin = "fā zhǎn", translation = "Развитие", level = 5),
                    Word(chinese = "进步", pinyin = "jìn bù", translation = "Прогресс", level = 5),
                    Word(chinese = "改革", pinyin = "gǎi gé", translation = "Реформа", level = 5),
                    Word(chinese = "开放", pinyin = "kāi fàng", translation = "Открытость", level = 5),
                    Word(chinese = "国际", pinyin = "guó jì", translation = "Международный", level = 5),
                    Word(chinese = "交流", pinyin = "jiāo liú", translation = "Обмен/Общение", level = 5),
                    Word(chinese = "合作", pinyin = "hé zuò", translation = "Сотрудничество", level = 5),
                    Word(chinese = "管理", pinyin = "guǎn lǐ", translation = "Управление", level = 5),
                    Word(chinese = "质量", pinyin = "zhì liàng", translation = "Качество", level = 5),
                    Word(chinese = "服务", pinyin = "fú wù", translation = "Сервис/Услуга", level = 5),
                    Word(chinese = "消费", pinyin = "xiāo fèi", translation = "Потребление", level = 5),
                    Word(chinese = "投资", pinyin = "tóu zī", translation = "Инвестиции", level = 5),
                    Word(chinese = "市场", pinyin = "shì chǎng", translation = "Рынок", level = 5),
                    Word(chinese = "品牌", pinyin = "pǐn pái", translation = "Бренд", level = 5),
                    Word(chinese = "广告", pinyin = "guǎng gào", translation = "Реклама", level = 5),
                    Word(chinese = "客户", pinyin = "kè hù", translation = "Клиент", level = 5),
                    Word(chinese = "满意", pinyin = "mǎn yì", translation = "Довольный", level = 5)
                )
                dao.insertWords(testWords)
            }

            //
            val ruleDao = database.ruleDao()
            val ruleCount = ruleDao.getRulesByLevel(1).size
            if (ruleCount == 0) {
                val rules = listOf(
                    // HSK 1
                    Rule(title = "Порядок слов", explanation = "В китайском языке порядок слов строгий: Подлежащее + Сказуемое + Дополнение. В отличие от русского, нельзя менять слова местами.", example = "我爱你 (wǒ ài nǐ) — Я тебя люблю.", level = 1),
                    Rule(title = "Вопросительная частица 吗", explanation = "Чтобы задать общий вопрос, достаточно добавить частицу 吗 (ma) в конец утвердительного предложения.", example = "你好吗？(nǐ hǎo ma?) — Как дела?", level = 1),
                    Rule(title = "Глагол 是 (shì)", explanation = "Глагол-связка 'быть'. В русском мы говорим 'Я студент' без глагола, а в китайском обязательно: 'Я есть студент'.", example = "我是学生 (wǒ shì xuésheng) — Я студент.", level = 1),
                    Rule(title = "Отрицание 不 (bù)", explanation = "Частица 不 ставится перед глаголом для отрицания. Для глагола 是 (быть) используется 不是.", example = "我不去 (wǒ bù qù) — Я не пойду.", level = 1),
                    Rule(title = "Притяжательная частица 的 (de)", explanation = "Ставится между определением и существительным, показывая принадлежность (чей-то).", example = "我的书 (wǒ de shū) — Моя книга.", level = 1),

                    // HSK 2
                    Rule(title = "Частица 了 (le)", explanation = "Частица 了 ставится после глагола и обозначает завершенность действия (прошедшее время).", example = "我吃了 (wǒ chī le) — Я поел.", level = 2),
                    Rule(title = "Конструкция 因为...所以", explanation = "Используется для выражения причины и следствия. 因为 (yīnwèi) — потому что, 所以 (suǒyǐ) — поэтому.", example = "因为下雨，所以我没去 (yīnwèi xiàyǔ, suǒyǐ wǒ méi qù) — Потому что шел дождь, я не пошел.", level = 2),
                    Rule(title = "Конструкция 正在 (zhèngzài)", explanation = "Указывает на действие, которое происходит прямо сейчас (Present Continuous).", example = "我正在吃饭 (wǒ zhèngzài chīfàn) — Я сейчас ем.", level = 2),
                    Rule(title = "Сравнение 比 (bǐ)", explanation = "Используется для сравнения двух объектов. Структура: А + 比 + Б + прилагательное.", example = "我比他高 (wǒ bǐ tā gāo) — Я выше него.", level = 2),
                    Rule(title = "Модальный глагол 可以 (kěyǐ)", explanation = "Означает 'можно', 'разрешено'. Ставится перед основным глаголом.", example = "我可以进来吗？(wǒ kěyǐ jìnlái ma?) — Можно войти?", level = 2),

                    // HSK 3
                    Rule(title = "Конструкция 把 (bǎ)", explanation = "Используется, когда нужно подчеркнуть, что сделали с объектом (перемещение, изменение).", example = "我把书放在桌子上 (wǒ bǎ shū fàng zài zhuōzi shàng) — Я положил книгу на стол.", level = 3),
                    Rule(title = "Пассивный залог 被 (bèi)", explanation = "Показывает, что действие направлено на подлежащее. Часто используется в негативном контексте.", example = "我的手机被偷了 (wǒ de shǒujī bèi tōu le) — Мой телефон украли.", level = 3),
                    Rule(title = "Конструкция 越来越 (yuè lái yuè)", explanation = "Означает 'чем дальше, тем больше'. Показывает постепенное изменение.", example = "天气越来越冷了 (tiānqì yuè lái yuè lěng le) — Погода становится все холоднее.", level = 3),
                    Rule(title = "Дополнение результата", explanation = "Показывает результат действия. Часто используется с глаголами 完 (закончить), 到 (достичь), 见 (увидеть).", example = "我做完了作业 (wǒ zuò wán le zuòyè) — Я сделал домашнее задание.", level = 3),
                    Rule(title = "Конструкция 除了...以外", explanation = "Означает 'кроме...'. Может использоваться как с '还' (и еще), так и с '都' (все).", example = "除了他以外，我们都去了 (chúle tā yǐwài, wǒmen dōu qù le) — Кроме него, мы все пошли.", level = 3),

                    // HSK 4
                    Rule(title = "Конструкция 越...越", explanation = "Означает 'чем..., тем...'. Показывает прогрессию.", example = "越学越有意思 (yuè xué yuè yǒu yìsi) — Чем больше учишь, тем интереснее.", level = 4),
                    Rule(title = "Конструкция 即使...也", explanation = "Означает 'даже если..., то...'. Выражает уступку.", example = "即使下雨，我也要去 (jíshǐ xiàyǔ, wǒ yě yào qù) — Даже если пойдет дождь, я пойду.", level = 4),
                    Rule(title = "Конструкция 无论...都", explanation = "Означает 'независимо от..., всегда...'.", example = "无论多难，我都要坚持 (wúlùn duō nán, wǒ dōu yào jiānchí) — Независимо от того, как трудно, я буду настаивать.", level = 4),
                    Rule(title = "Конструкция 不但...而且", explanation = "Означает 'не только..., но и...'. Используется для усиления.", example = "他不但聪明，而且很努力 (tā bùdàn cōngmíng, érqiě hěn nǔlì) — Он не только умный, но и очень трудолюбивый.", level = 4),
                    Rule(title = "Конструкция 既然...就", explanation = "Означает 'раз уж..., то...'. Используется, когда причина уже известна.", example = "既然你来了，就一起吃饭吧 (jìrán nǐ lái le, jiù yīqǐ chīfàn ba) — Раз уж ты пришел, давай поедим вместе.", level = 4),

                    // HSK 5
                    Rule(title = "Конструкция 与其...不如", explanation = "Означает 'вместо того чтобы..., лучше...'. Выражает предпочтение.", example = "与其在家看电视，不如出去走走 (yǔqí zài jiā kàn diànshì, bùrú chūqù zǒuzǒu) — Вместо того чтобы смотреть телевизор дома, лучше пойти погулять.", level = 5),
                    Rule(title = "Конструкция 宁可...也不", explanation = "Означает 'лучше..., чем...'. Выражает решимость.", example = "我宁可饿死，也不吃这个 (wǒ nìngkě èsǐ, yě bù chī zhège) — Я лучше умру с голоду, чем буду это есть.", level = 5),
                    Rule(title = "Конструкция 之所以...是因为", explanation = "Означает 'причина того, что... заключается в...'.", example = "他之所以成功，是因为他很努力 (tā zhīsuǒyǐ chénggōng, shì yīnwèi tā hěn nǔlì) — Причина его успеха в том, что он очень трудолюбив.", level = 5),
                    Rule(title = "Конструкция 哪怕...也", explanation = "Означает 'даже если...'. Похоже на 即使, но с более сильным оттенком.", example = "哪怕再难，我也要试试 (nǎpà zài nán, wǒ yě yào shìshi) — Даже если будет очень трудно, я попробую.", level = 5),
                    Rule(title = "Конструкция 总的来说", explanation = "Означает 'в целом', 'в общем'. Используется для подведения итога.", example = "总的来说，这个项目很成功 (zǒng de lái shuō, zhège xiàngmù hěn chénggōng) — В целом, этот проект очень успешен.", level = 5)
                )
                ruleDao.insertRules(rules)
            }
        }
    }
}