package com.example.easylearn.grammar

import com.example.easylearn.grammar.util.CefrLevel
import com.example.easylearn.grammar.util.RequiredWordType

data class GrammarTopicRule(
    val id: String,
    val level: CefrLevel,
    val title: String,
    val shortSummary: String,
    val formula: String,
    val explanation: String,
    val keyPoints: List<String>,
    val requiredWords: Map<RequiredWordType, Int>
)

object GermanGrammarBook {

    val allTopics: List<GrammarTopicRule> = listOf(

        // =============================================
        // УРОВЕНЬ A1 — ФУНДАМЕНТ
        // =============================================

        GrammarTopicRule(
            id = "a1_word_order",
            level = CefrLevel.A1,
            title = "Порядок слов (Глагол на 2-м месте)",
            shortSummary = "Главное правило немецкого предложения",
            formula = "[Подлежащее / Время] + [Глагол (2-е место)] + [Остальное]",
            explanation = "В обычном утвердительном предложении спрягаемый глагол всегда стоит строго на 2-м месте. Если на 1-е место вынести время (heute, morgen), то подлежащее уходит сразу после глагола.",
            keyPoints = listOf(
                "Прямой порядок: Ich arbeite heute.",
                "Обратный порядок: Heute arbeite ich.",
                "Глагол всегда согласуется с лицом (ich -e, du -st, er/sie/es -t)."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "a1_questions",
            level = CefrLevel.A1,
            title = "Вопросительные предложения (Ja/Nein и W-Fragen)",
            shortSummary = "Глагол на 1-м месте (без вопросительного слова) или на 2-м (с W-словом)",
            formula = "[Глагол (1-е место)] + [Лицо] + [Остальное]?  |  [Wann] + [Глагол] + [Лицо]?",
            explanation = "В вопросе без вопросительного слова (ответ «Да/Нет») глагол выносится на самое 1-е место. Если есть вопросительное слово (Wann, Warum, Wo), оно занимает 1-е место, а глагол — 2-е.",
            keyPoints = listOf(
                "Ja/Nein: Arbeitest du heute?",
                "W-Frage: Wann arbeitest du?"
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "a1_akkusativ",
            level = CefrLevel.A1,
            title = "Винительный падеж (Akkusativ)",
            shortSummary = "Кого? Что? — меняется только мужской род (der → den)",
            formula = "[Лицо] + [Глагол] + [Akk: den/die/das] + [Сущ.]",
            explanation = "Большинство немецких глаголов (haben, sehen, suchen, brauchen, mögen) требуют Akkusativ. Меняется только мужской род: der → den, ein → einen.",
            keyPoints = listOf(
                "der → den / ein → einen",
                "die → die / eine → eine",
                "das → das / ein → ein"
            ),
            requiredWords = mapOf(RequiredWordType.NOUN_WITH_ARTICLE to 1)
        ),

        GrammarTopicRule(
            id = "a1_negation_kein",
            level = CefrLevel.A1,
            title = "Отрицание существительных (kein)",
            shortSummary = "Отрицаем предмет: kein / keine / keinen",
            formula = "[Лицо] + [Глагол (2-е место)] + [kein/keine/keinen] + [Сущ.]",
            explanation = "Перед существительным без определённого артикля для отрицания ставится kein. Его окончания полностью совпадают с неопределённым артиклем ein.",
            keyPoints = listOf(
                "Nominativ: der → kein, die → keine, das → kein",
                "Akkusativ: der → keinen, die → keine, das → kein"
            ),
            requiredWords = mapOf(RequiredWordType.NOUN_WITH_ARTICLE to 1)
        ),

        GrammarTopicRule(
            id = "a1_negation_nicht",
            level = CefrLevel.A1,
            title = "Отрицание глаголов (nicht)",
            shortSummary = "Куда ставить nicht при отрицании действия",
            formula = "[Лицо] + [Глагол (2-е место)] + [Время] + [nicht (в конце)]",
            explanation = "Когда отрицается само действие, слово nicht уходит в конец предложения. Если у глагола отделяемая приставка, nicht встаёт прямо перед ней.",
            keyPoints = listOf(
                "Обычный глагол: Ich arbeite heute nicht.",
                "Отделяемая приставка: Er fängt heute nicht an."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "a1_modal_verbs",
            level = CefrLevel.A1,
            title = "Модальные глаголы (Рамочная конструкция)",
            shortSummary = "können, müssen, wollen + инфинитив в конце",
            formula = "[Лицо] + [Модальный (2-е место)] + [Время] + [Инфинитив (в конце)]",
            explanation = "Модальный глагол стоит на 2-м месте и спрягается, а основной глагол уходит в самый конец в начальной форме (Infinitiv).",
            keyPoints = listOf(
                "können: ich kann, wir können",
                "müssen: ich muss, wir müssen",
                "wollen: ich will, wir wollen"
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "a1_imperativ",
            level = CefrLevel.A1,
            title = "Повелительное наклонение (Imperativ)",
            shortSummary = "Просьбы и команды на «Вы» (Sie) и «вы» (ihr)",
            formula = "[Инфинитив] + [Sie] + [bitte]!  |  [Форма ihr] + [bitte]!",
            explanation = "Вежливая форма (Sie) строится проще всего: берём инфинитив и ставим после него Sie (Kommen Sie bitte!). Для группы людей (ihr) берётся форма глагола для ihr без местоимения.",
            keyPoints = listOf(
                "На «Вы»: Arbeiten Sie bitte!",
                "На «вы» (группа): Arbeitet bitte!"
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        // =============================================
        // УРОВЕНЬ A2 — ПАДЕЖИ, ПРОШЕДШЕЕ И ПРИДАТОЧНЫЕ
        // =============================================

        GrammarTopicRule(
            id = "a2_dativ_prepositions",
            level = CefrLevel.A2,
            title = "Предлоги с Dativ (mit, bei, nach, seit, zu, aus, von)",
            shortSummary = "После этих предлогов всегда идёт Dativ",
            formula = "[Предлог Dat] + [dem / der / einem / einer] + [Сущ.]",
            explanation = "Предлоги aus, bei, mit, nach, seit, von, zu всегда требуют Dativ. Мужской и средний род меняются на dem (einem), женский — на der (einer).",
            keyPoints = listOf(
                "der / das → dem (einem)",
                "die → der (einer)"
            ),
            requiredWords = mapOf(RequiredWordType.NOUN_WITH_ARTICLE to 1)
        ),

        GrammarTopicRule(
            id = "a2_akk_prepositions",
            level = CefrLevel.A2,
            title = "Предлоги с Akkusativ (für, ohne, durch, gegen, um)",
            shortSummary = "После этих предлогов всегда идёт Akkusativ",
            formula = "[Предлог Akk] + [den / die / das] + [Сущ.]",
            explanation = "Предлоги durch, für, gegen, ohne, um всегда требуют Akkusativ.",
            keyPoints = listOf(
                "für den / die / das",
                "ohne den / die / das"
            ),
            requiredWords = mapOf(RequiredWordType.NOUN_WITH_ARTICLE to 1)
        ),

        GrammarTopicRule(
            id = "a2_wo_wohin",
            level = CefrLevel.A2,
            title = "Движение и покой (Wohin? → Akk / Wo? → Dat)",
            shortSummary = "Предлоги двойного управления (Wechselpräpositionen)",
            formula = "Wohin? (куда) → Akk (den/die/das)  |  Wo? (где) → Dat (dem/der)",
            explanation = "9 предлогов места (in, an, auf, unter, über, vor, hinter, neben, zwischen) требуют Akkusativ при движении (куда?) и Dativ при покое (где?).",
            keyPoints = listOf(
                "Движение (Akk): Ich lege es neben den Tisch.",
                "Покой (Dat): Es liegt neben dem Tisch."
            ),
            requiredWords = mapOf(RequiredWordType.NOUN_WITH_ARTICLE to 1)
        ),

        GrammarTopicRule(
            id = "a2_perfekt_frame",
            level = CefrLevel.A2,
            title = "Прошедшее время Perfekt",
            shortSummary = "haben/sein на 2-м месте, Partizip II — в конце",
            formula = "[Лицо] + [haben / sein (2-е место)] + [Время] + [Partizip II (в конце)]",
            explanation = "Главное разговорное прошедшее время. Вспомогательный глагол стоит на 2-м месте, Partizip II — в самом конце.",
            keyPoints = listOf(
                "С haben: большинство глаголов.",
                "С sein: движение и смена состояния."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "a2_praeteritum",
            level = CefrLevel.A2,
            title = "Письменное прошедшее (Präteritum)",
            shortSummary = "Простая форма прошедшего времени (2-я форма глагола)",
            formula = "[Лицо] + [Глагол в Präteritum (2-е место)] + [gestern]",
            explanation = "Präteritum используется в рассказах, новостях и книгах, а для sein, haben и модальных глаголов — и в обычной речи.",
            keyPoints = listOf(
                "ich / er / sie / es имеют одинаковую форму без окончания -t (ich ging, er ging).",
                "Пример: Ich arbeitete gestern."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "a2_nebensatz_weil",
            level = CefrLevel.A2,
            title = "Придаточные с weil / dass / wenn",
            shortSummary = "Союзы, отправляющие глагол в самый конец",
            formula = "[Главная часть,] + [weil / dass] + [Лицо] + [Время] + [Глагол (в конце)]",
            explanation = "После подчинительных союзов (weil, dass, wenn, obwohl) спрягаемый глагол уходит в конец. Отделяемая приставка при этом срастается обратно с глаголом.",
            keyPoints = listOf(
                "Перед союзом всегда ставится запятая.",
                "Пример: Ich bleibe hier, weil ich heute arbeite."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        // =============================================
        // УРОВЕНЬ B1 — СЛОЖНЫЕ КОНСТРУКЦИИ
        // =============================================

        GrammarTopicRule(
            id = "b1_futur",
            level = CefrLevel.B1,
            title = "Будущее время (Futur I)",
            shortSummary = "werden на 2-м месте + Infinitiv в конце",
            formula = "[Лицо] + [werden (2-е место)] + [Время] + [Infinitiv (в конце)]",
            explanation = "Используется для планов, обещаний и предположений о будущем.",
            keyPoints = listOf(
                "ich werde, du wirst, er wird, wir werden",
                "Пример: Wir werden morgen arbeiten."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "b1_genitiv",
            level = CefrLevel.B1,
            title = "Родительный падеж (Genitiv)",
            shortSummary = "Предлоги wegen, während, trotz — des (+s) и der",
            formula = "[wegen / während] + [des / der] + [Сущ. (+(e)s для der/das)]",
            explanation = "В Genitiv мужской и средний род получают артикль des и окончание -s/-es у существительного. Женский род меняется на der без окончания.",
            keyPoints = listOf(
                "der / das → des + сущ. + (e)s",
                "die → der"
            ),
            requiredWords = mapOf(RequiredWordType.NOUN_WITH_ARTICLE to 1)
        ),

        GrammarTopicRule(
            id = "b1_relativsatz",
            level = CefrLevel.B1,
            title = "Относительные придаточные (Relativsätze)",
            shortSummary = "Конструкция «который / которую» с глаголом в конце",
            formula = "[Das ist der/die/das Сущ.,] + [den/die/das (Akk)] + [ich] + [brauche]",
            explanation = "Относительное местоимение (der, die, das, den, dem) берёт род у существительного из главной части, а падеж — от глагола в придаточной части. Глагол уходит в конец.",
            keyPoints = listOf(
                "Пример (der → den): Das ist der Tisch, den ich brauche.",
                "Пример (die → die): Das ist die Lampe, die ich brauche."
            ),
            requiredWords = mapOf(RequiredWordType.NOUN_WITH_ARTICLE to 1)
        ),

        GrammarTopicRule(
            id = "b1_plusquamperfekt",
            level = CefrLevel.B1,
            title = "Предпрошедшее время (Plusquamperfekt)",
            shortSummary = "Действие, которое произошло раньше другого в прошлом",
            formula = "[Лицо] + [hatte / war (2-е место)] + [schon] + [Partizip II (в конце)]",
            explanation = "Строится как Perfekt, но вспомогательные глаголы haben/sein ставятся в Präteritum (hatte / war). Часто используется с союзом nachdem.",
            keyPoints = listOf(
                "haben → hatte (Ich hatte schon gearbeitet.)",
                "sein → war (Ich war schon gefahren.)"
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "b1_konjunktiv2",
            level = CefrLevel.B1,
            title = "Konjunktiv II (Вежливость, желания и гипотетические ситуации)",
            shortSummary = "würde, könnte, müsste, sollte, hätte и wäre",
            formula = "[Лицо] + [würde / könnte / müsste / sollte] + [Infinitiv]",
            explanation = "Konjunktiv II используется для выражения желаний, вежливых просьб, возможностей, необходимости, рекомендаций и нереальных ситуаций. Формы hätte и wäre используются как самостоятельные формы глаголов haben и sein.",
            keyPoints = listOf(
                "würde + Infinitiv: Ich würde gern kommen.",
                "könnte + Infinitiv: Ich könnte dir helfen.",
                "müsste + Infinitiv: Ich müsste arbeiten.",
                "sollte + Infinitiv: Du solltest mehr lernen.",
                "hätte: Ich hätte mehr Zeit.",
                "wäre: Ich wäre glücklich."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "b1_infinitiv_zu",
            level = CefrLevel.B1,
            title = "Конструкция Infinitiv mit zu",
            shortSummary = "Ich versuche, ... zu + Infinitiv (и um ... zu)",
            formula = "[Ich versuche,] + [heute] + [zu + Инфинитив (в конце)]",
            explanation = "После versuchen, vergessen, anfangen, Es ist wichtig перед инфинитивом ставится zu. В отделяемых приставках zu встаёт внутрь (anzufangen).",
            keyPoints = listOf(
                "Обычный: zu arbeiten",
                "С отделяемой приставкой: anzufangen, aufzustehen"
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        // =============================================
        // УРОВЕНЬ B2 — ПРОДВИНУТЫЙ СИНТАКСИС
        // =============================================

        GrammarTopicRule(
            id = "b2_passiv",
            level = CefrLevel.B2,
            title = "Страдательный залог (Passiv Präsens)",
            shortSummary = "werden + Partizip II (действие над объектом)",
            formula = "[Объект] + [wird (2-е место)] + [heute] + [Partizip II (в конце)]",
            explanation = "Показывает процесс, совершаемый над объектом (кем-то). Важно не путать с Futur I (werden + Infinitiv).",
            keyPoints = listOf(
                "Passiv Präsens: Es wird heute gemacht.",
                "Исполнитель вводится через von + Dativ."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "b2_passiv_praeteritum",
            level = CefrLevel.B2,
            title = "Passiv в прошлом (wurde + Partizip II)",
            shortSummary = "Страдательный залог в Präteritum",
            formula = "[Объект] + [wurde (2-е место)] + [gestern] + [Partizip II (в конце)]",
            explanation = "В прошедшем времени для Passiv почти всегда используется wurde (вместо громоздкого ist ... worden).",
            keyPoints = listOf(
                "Пример: Es wurde gestern gemacht.",
                "Множественное число: Sie wurden gestern gemacht."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),
        GrammarTopicRule(
            id = "b2_passiv_perfekt",
            level = CefrLevel.B2,
            title = "Passiv Perfekt (ist + Partizip II + worden)",
            shortSummary = "Страдательный залог в Perfekt",
            formula = "[Объект] + [ist/sind] + [Partizip II] + worden",
            explanation = "Passiv Perfekt образуется с помощью глагола sein, Partizip II основного глагола и слова worden.",
            keyPoints = listOf(
                "Пример: Es ist gestern gemacht worden.",
                "Множественное число: Sie sind gestern gemacht worden."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),
        GrammarTopicRule(
            id = "b2_passiv_modalverben",
            level = CefrLevel.B2,
            title = "Passiv mit Modalverben",
            shortSummary = "Пассив с модальными глаголами",
            formula = "[Объект] + [Modalverb] + [Partizip II] + werden",
            explanation = "Пассив с модальными глаголами образуется с помощью модального глагола в личной форме, Partizip II основного глагола и werden в конце предложения.",
            keyPoints = listOf(
                "Пример: Das muss gemacht werden.",
                "Können: Die Tür kann geöffnet werden.",
                "Sollen: Das Problem soll gelöst werden.",
                "Dürfen: Die Arbeit darf nicht unterbrochen werden."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "b2_konjunktiv2_past",
            level = CefrLevel.B2,
            title = "Konjunktiv II в прошлом (Сожаления)",
            shortSummary = "hätte / wäre + Partizip II («сделал бы тогда»)",
            formula = "[Лицо] + [hätte / wäre (2-е место)] + [gestern] + [Partizip II (в конце)]",
            explanation = "Выражает нереальное действие в прошлом или сожаление: «Я бы вчера это сделал, но...». Выбор hätte/wäre такой же, как haben/sein в Perfekt.",
            keyPoints = listOf(
                "С haben → hätte: Ich hätte gestern gearbeitet.",
                "С sein → wäre: Ich wäre gestern gekommen."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "b2_double_conjunctions",
            level = CefrLevel.B2,
            title = "Двойные союзы (sowohl ... als auch)",
            shortSummary = "Как ..., так и ... / Не только ..., но и ...",
            formula = "[Лицо + Глагол] + [sowohl] + [Akk 1] + [als auch] + [Akk 2]",
            explanation = "Связывают два однородных члена предложения, сохраняя требуемый падеж для обоих существительных.",
            keyPoints = listOf(
                "sowohl ... als auch (как ..., так и ...)",
                "nicht nur ... sondern auch (не только ..., но и ...)",
                "entweder ... oder (или ..., или ...)"
            ),
            requiredWords = mapOf(RequiredWordType.NOUN_WITH_ARTICLE to 2)
        ),
        GrammarTopicRule(
            id = "b2_indirekte_rede",
            level = CefrLevel.B2,
            title = "Indirekte Rede (Konjunktiv I)",
            shortSummary = "Косвенная речь в немецком языке",
            formula = "[Er sagt,] + [er] + [Konjunktiv I] + [...]",
            explanation = "Konjunktiv I используется для передачи чужих слов без прямого цитирования. Особенно часто встречается в новостях, отчётах и официальной речи.",
            keyPoints = listOf(
                "sein → er sei",
                "haben → er habe",
                "kommen → er komme",
                "arbeiten → er arbeite",
                "werden → er werde"
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        // =============================================
        // УРОВЕНЬ C1 — ОФИЦИАЛЬНЫЙ СТИЛЬ И ТОНКОСТИ
        // =============================================

        GrammarTopicRule(
            id = "c1_konjunktiv1",
            level = CefrLevel.C1,
            title = "Косвенная речь (Konjunktiv I)",
            shortSummary = "Передача чужих слов в новостях и отчётах",
            formula = "[Er sagt,] + [er] + [Основа + e (Konjunktiv I)] + [heute]",
            explanation = "В прессе и деловой речи чужое высказывание передаётся через Konjunktiv I (основа инфинитива + -e для 3-го лица: er komme, er arbeite, er sei).",
            keyPoints = listOf(
                "sein → er sei, haben → er habe",
                "Обычные глаголы: основа + -e"
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "c1_tekamolo",
            level = CefrLevel.C1,
            title = "Порядок обстоятельств (TeKaMoLo)",
            shortSummary = "Temporal (когда) → Kausal (почему) → Modal (как) → Lokal (где)",
            formula = "[Лицо] + [Глагол] + [Когда (Te)] + [Как (Mo)] + [Где (Lo)]",
            explanation = "При нескольких обстоятельствах в средней части предложения действует строгая последовательность Te-Ka-Mo-Lo.",
            keyPoints = listOf(
                "Te: heute, morgen",
                "Mo: gern, schnell",
                "Lo: hier, zu Hause"
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "c1_zustandspassiv",
            level = CefrLevel.C1,
            title = "Пассив состояния (Zustandspassiv)",
            shortSummary = "sein + Partizip II (результат действия, а не процесс)",
            formula = "[Объект] + [ist (2-е место)] + [schon] + [Partizip II (в конце)]",
            explanation = "В отличие от Vorgangspassiv (wird gemacht — делается), Zustandspassiv (ist gemacht — уже сделано) описывает готовое состояние после завершения действия.",
            keyPoints = listOf(
                "Процесс: Das Fenster wird geöffnet.",
                "Состояние: Das Fenster ist geöffnet."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "c1_passiversatz",
            level = CefrLevel.C1,
            title = "Заменители пассива (sein + zu + Infinitiv)",
            shortSummary = "«Это нужно / можно сделать» без слова werden",
            formula = "[Es] + [ist (2-е место)] + [heute] + [zu + Инфинитив (в конце)]",
            explanation = "Конструкция «sein + zu + Infinitiv» в официальном и техническом немецком заменяет Passiv с модальными глаголами müssen или können.",
            keyPoints = listOf(
                "Es ist zu prüfen = Es muss/kann geprüft werden.",
                "С отделяемой приставкой: Es ist anzufangen."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "c1_subjective_modals",
            level = CefrLevel.C1,
            title = "Субъективные модальные глаголы (Предположения)",
            shortSummary = "muss / dürfte / soll — степень уверенности говорящего",
            formula = "[Er] + [dürfte (2-е место)] + [heute] + [Инфинитив (в конце)]",
            explanation = "Модальные глаголы могут выражать не обязанность, а оценку вероятности: müsste/dürfte (вероятно, должно быть), soll (говорят, что он...).",
            keyPoints = listOf(
                "Er dürfte heute arbeiten (Он, вероятно, сегодня работает).",
                "Er soll heute arbeiten (Говорят, он сегодня работает)."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        // =============================================
        // УРОВЕНЬ C2 — ВЕРШИНА (ЭВЕРЕСТ)
        // =============================================

        GrammarTopicRule(
            id = "c2_futur2",
            level = CefrLevel.C2,
            title = "Futur II (Завершённое будущее и предположение о прошлом)",
            shortSummary = "werden + Partizip II + haben/sein в самом конце",
            formula = "[Лицо] + [wird (2-е место)] + [es wohl] + [Partizip II] + [haben/sein]",
            explanation = "Futur II описывает либо действие, которое уже завершится к моменту в будущем, либо уверенное предположение о прошлом («Он, наверное, уже это сделал»).",
            keyPoints = listOf(
                "Двойная рамка: wird ... gemacht haben / wird ... gekommen sein.",
                "Слова-маркеры: wohl, sicher, bestimmt."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "c2_doppelter_infinitiv",
            level = CefrLevel.C2,
            title = "Двойной инфинитив в придаточном (Ersatzinfinitiv)",
            shortSummary = "Подводный камень: haben встаёт ПЕРЕД двумя инфинитивами",
            formula = "[..., weil] + [Лицо] + [heute] + [hat] + [Инфинитив] + [müssen]",
            explanation = "Один из главных подводных камней немецкого C2: в придаточном предложении с модальным глаголом в Perfekt вспомогательный глагол «hat» уходит НЕ в самый конец, а ставится ПЕРЕД обоими инфинитивами.",
            keyPoints = listOf(
                "НЕПРАВИЛЬНО: ..., weil er arbeiten müssen hat.",
                "ПРАВИЛЬНО: ..., weil er hat arbeiten müssen."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "c2_als_ob",
            level = CefrLevel.C2,
            title = "Нереальные сравнения (als ob + Konjunktiv II)",
            shortSummary = "«Как будто бы...» — скрытый Konjunktiv и порядок слов",
            formula = "[Er tut so,] + [als ob] + [er] + [heute] + [Инфинитив] + [würde]",
            explanation = "После «als ob» (как будто) используется Konjunktiv II, а глагол уходит в конец. Вариант ещё выше уровнем — опустить «ob», тогда глагол встаёт сразу после «als» (als würde er...).",
            keyPoints = listOf(
                "С ob: Er tut so, als ob er heute arbeiten würde.",
                "Без ob (высший стиль): Er tut so, als würde er heute arbeiten."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "c2_sich_lassen",
            level = CefrLevel.C2,
            title = "Конструкция sich lassen + Infinitiv",
            shortSummary = "Элегантный заменитель Passiv + können («поддаётся / можно»)",
            formula = "[Das] + [lässt sich (2-е место)] + [leicht] + [Инфинитив (в конце)]",
            explanation = "Глагол sich lassen + Infinitiv выражает возможность выполнения действия над объектом (эквивалент kann ... werden) и звучит максимально естественно на уровне C2.",
            keyPoints = listOf(
                "Das lässt sich leicht erklären (= Das kann leicht erklärt werden).",
                "Подводный камень: в Perfekt тоже даёт двойной инфинитив."
            ),
            requiredWords = mapOf(RequiredWordType.VERB to 1)
        ),

        GrammarTopicRule(
            id = "c2_partizip_attribut",
            level = CefrLevel.C2,
            title = "Распространённое причастное определение",
            shortSummary = "Книжный и юридический стиль: определение между артиклем и сущ.",
            formula = "[der / die / das] + [heute] + [Partizip II + e] + [Сущ.]",
            explanation = "Вместо длинного придаточного предложения («книга, которая была куплена вчера») в немецком C2 всё определение встраивают между артиклем и существительным.",
            keyPoints = listOf(
                "После определённого артикля в Nominativ у причастия всегда окончание -e.",
                "Пример: das heute gelesene Buch."
            ),
            requiredWords = mapOf(
                RequiredWordType.NOUN_WITH_ARTICLE to 1,
                RequiredWordType.VERB to 1
            )
        )
    )

    fun getByLevel(level: CefrLevel): List<GrammarTopicRule> =
        allTopics.filter { it.level == level }

    fun getById(id: String): GrammarTopicRule? =
        allTopics.firstOrNull { it.id == id }
}