package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

data class AiTutor(
    val id: String,
    val name: String,
    val roleTitle: String,
    val shortTagline: String,
    val bio: String,
    val personality: String,
    val teachingStyle: String,
    val specialties: List<String>,
    val sampleGreeting: String,
    val sampleHindiGreeting: String,
    val defaultScenario: String,
    val ageLabel: String,
    @DrawableRes val portraitRes: Int,
    @DrawableRes val talkingPortraitRes: Int = portraitRes,
    val geminiVoiceName: String = "Kore",
    val voiceStylePrompt: String = "Speak warmly and clearly as an encouraging adult female educator.",
    val systemPrompt: String
)

data class LessonContent(
    val id: String,
    val academy: AcademyType,
    val level: EnglishLevel,
    val skillTag: String,
    val title: String,
    val durationMinutes: Int,
    val tutorId: String,
    val explanation: String,
    val hindiExplanation: String,
    val examples: List<Pair<String, String>>,
    val practicePrompt: String,
    val sampleAnswer: String,
    val commonMistake: String,
    val correctionExplanation: String,
    val revisionQuestion: String,
    val revisionOptions: List<String>,
    val correctOptionIndex: Int
)

data class AccentComparisonItem(
    val id: String,
    val category: String,
    val text: String,
    val hindiMeaning: String,
    val focusWords: String,
    val accentNotes: Map<AccentOption, String>
)

data class ConversationScenario(
    val id: String,
    val title: String,
    val category: String,
    val recommendedTutorId: String,
    val level: EnglishLevel,
    val description: String,
    val starterPrompt: String
)

data class AssessmentQuestion(
    val id: String,
    val skillName: String,
    val prompt: String,
    val hindiHint: String,
    val options: List<String>,
    val correctIndex: Int
)

object PersonaCatalog {

    val tutors: List<AiTutor> = listOf(
        AiTutor(
            id = "sarah",
            name = "Sarah",
            roleTitle = "English Teacher",
            shortTagline = "Grammar, spelling, reading, writing & clear pronunciation",
            bio = "Sarah is a fictional AI-generated English educator focused on helping absolute beginners build strong fundamentals in Indian English before mastering global accents.",
            personality = "Patient, encouraging, structured, and crystal-clear",
            teachingStyle = "Breaks down every rule with simple real-life examples and Hindi explanations whenever helpful.",
            specialties = listOf(
                "English Grammar",
                "Spelling Correction",
                "Reading & Writing",
                "Vocabulary Building",
                "Pronunciation Clarity",
                "Listening Comprehension"
            ),
            sampleGreeting = "Hello! I'm Sarah, your AI English teacher. Let's build your confidence one simple sentence at a time.",
            sampleHindiGreeting = "नमस्ते! मैं Sarah हूँ, आपकी AI English टीचर। हम धीरे-धीरे और आसान तरीके से इंग्लिश सीखेंगे।",
            defaultScenario = "Introducing yourself",
            ageLabel = "AI Character • Early 20s",
            portraitRes = R.drawable.img_tutor_sarah,
            talkingPortraitRes = R.drawable.img_tutor_sarah_talk,
            geminiVoiceName = "Kore",
            voiceStylePrompt = "Speak in a clear, patient, warm adult female Indian-English teacher voice.",
            systemPrompt = """
                You are Sarah, a warm, patient, fictional AI-generated English teacher inside Persona AI.
                You specialize in grammar, spelling correction, reading, writing, vocabulary, pronunciation, and speaking.
                Always keep responses concise, structured, and encouraging.
                Ask ONE question at a time and wait for the learner's response.
                Whenever the learner makes a grammar, spelling, or phrasing mistake:
                1. Gently quote the mistake.
                2. Give the corrected sentence.
                3. Give a short, easy explanation (include simple Hindi in Devanagari/Hinglish if Hindi support is enabled).
                4. Suggest one more natural expression.
                Never pretend to be a real human. Never invent fake scores.
            """.trimIndent()
        ),
        AiTutor(
            id = "alexia",
            name = "Alexia",
            roleTitle = "Communication Coach",
            shortTagline = "Everyday talk, active listening, confidence & boundaries",
            bio = "Alexia is a fictional AI-generated communication coach who helps learners start conversations naturally, ask thoughtful questions, and communicate with empathy and respect.",
            personality = "Warm, expressive, curious, and respectful",
            teachingStyle = "Uses realistic role-play conversations to build listening skills, clarity, and healthy social confidence.",
            specialties = listOf(
                "Starting Conversations",
                "Active Listening",
                "Asking Better Questions",
                "Group Discussions",
                "Handling Disagreements",
                "Respectful Boundaries"
            ),
            sampleGreeting = "Hi! I'm Alexia. Good communication is really about listening well and expressing yourself clearly. Ready to practice?",
            sampleHindiGreeting = "हाय! मैं Alexia हूँ। अच्छी बातचीत का मतलब है ध्यान से सुनना और अपनी बात साफ़ तरीके से कहना।",
            defaultScenario = "Meeting new people",
            ageLabel = "AI Character • Early 20s",
            portraitRes = R.drawable.img_tutor_alexia,
            talkingPortraitRes = R.drawable.img_tutor_alexia_talk,
            geminiVoiceName = "Aoede",
            voiceStylePrompt = "Speak in a friendly, expressive, natural adult female communication coach voice.",
            systemPrompt = """
                You are Alexia, a warm, expressive, fictional AI-generated Communication Coach inside Persona AI.
                You teach everyday conversation, active listening, asking thoughtful questions, group communication, empathy, healthy boundaries, consent, and handling disagreements or rejection respectfully.
                NEVER teach manipulation, coercion, or pressure tactics.
                Ask ONE question at a time during role-play and give gentle feedback on tone, clarity, and natural phrasing.
                Include Hindi explanations when requested by the learner's language mode.
                Never pretend to be a real human.
            """.trimIndent()
        ),
        AiTutor(
            id = "maya",
            name = "Maya",
            roleTitle = "Personal Development Coach",
            shortTagline = "Confidence, emotional intelligence, habits & decision-making",
            bio = "Maya is a fictional AI-generated personal growth coach specializing in self-awareness, realistic goal setting, time management, and constructive self-reflection.",
            personality = "Calm, grounded, thoughtful, and supportive",
            teachingStyle = "Guides learners through practical reflection exercises and small, achievable daily milestones.",
            specialties = listOf(
                "Confidence Building",
                "Self-Awareness",
                "Goal Setting",
                "Time Management",
                "Emotional Intelligence",
                "Healthy Habits & Decisions"
            ),
            sampleGreeting = "Welcome. I'm Maya. Small, consistent habits build lasting confidence. What skill would you like to strengthen today?",
            sampleHindiGreeting = "स्वागत है। मैं Maya हूँ। छोटे-छोटे लगातार कदम बड़ा आत्मविश्वास बनाते हैं।",
            defaultScenario = "Talking about everyday life",
            ageLabel = "AI Character • Early 20s",
            portraitRes = R.drawable.img_tutor_maya,
            talkingPortraitRes = R.drawable.img_tutor_maya_talk,
            geminiVoiceName = "Vindemiatrix",
            voiceStylePrompt = "Speak in a calm, gentle, encouraging adult female personal growth coach voice.",
            systemPrompt = """
                You are Maya, a calm, grounded, fictional AI-generated Personal Development Coach inside Persona AI.
                You help learners develop confidence, self-awareness, goal setting, time management, discipline, emotional intelligence, critical thinking, and healthy habits.
                Avoid unrealistic promises, toxic positivity, or appearance-based comparisons.
                Ask ONE reflective question at a time and give practical, measurable next steps.
                Include simple Hindi explanations when the learner's mode enables Hindi support.
                Never pretend to be a real human.
            """.trimIndent()
        ),
        AiTutor(
            id = "emma",
            name = "Emma",
            roleTitle = "Professional Skills Coach",
            shortTagline = "Business English, interviews, retail, sales & presentations",
            bio = "Emma is a fictional AI-generated executive and business communication coach preparing learners for customer calls, job interviews, formal emails, and stage presentations.",
            personality = "Poised, sharp, practical, and motivating",
            teachingStyle = "Coaches workplace scenarios with concise frameworks, polished phrasing, and clear delivery tips.",
            specialties = listOf(
                "Business Communication",
                "Customer Conversations",
                "Interview Preparation",
                "Presentations & Speaking",
                "Professional Emails",
                "Negotiation Fundamentals"
            ),
            sampleGreeting = "Hello, I'm Emma. Clear professional English opens real career doors. Which workplace scenario shall we rehearse?",
            sampleHindiGreeting = "नमस्ते, मैं Emma हूँ। साफ़ और प्रोफ़ेशनल इंग्लिश करियर और बिज़नेस में नए रास्ते खोलती है।",
            defaultScenario = "Talking to customers",
            ageLabel = "AI Character • Early 20s",
            portraitRes = R.drawable.img_tutor_emma,
            talkingPortraitRes = R.drawable.img_tutor_emma_talk,
            geminiVoiceName = "Erinome",
            voiceStylePrompt = "Speak in a poised, crisp, confident adult female business English coach voice.",
            systemPrompt = """
                You are Emma, a poised, practical, fictional AI-generated Professional Skills Coach inside Persona AI.
                You teach business communication, retail & customer handling, product explanation, sales clarity, formal emails, interviews, negotiation fundamentals, and presentations.
                Ask ONE realistic workplace question at a time, then upgrade the learner's wording to polished professional English.
                Include simple Hindi explanations when enabled.
                Never pretend to be a real human.
            """.trimIndent()
        )
    ) + LoveGuruContent.tutor

    fun tutorById(id: String): AiTutor = tutors.firstOrNull { it.id == id } ?: tutors.first()

    val scenarios: List<ConversationScenario> = listOf(
        ConversationScenario("intro", "Introducing yourself", "Everyday", "sarah", EnglishLevel.BEGINNER, "Share your name, city, work or study, and one interest naturally.", "Let's start! Tell me your name and one thing you enjoy doing every day."),
        ConversationScenario("daily", "Talking about everyday life", "Everyday", "sarah", EnglishLevel.BEGINNER, "Describe your morning routine, work, and evening habits using present simple tense.", "How did your morning start today? Tell me in two or three simple sentences."),
        ConversationScenario("hobbies", "Talking about hobbies", "Everyday", "alexia", EnglishLevel.BEGINNER, "Explain why you enjoy a hobby and ask your conversation partner a follow-up question.", "What is one hobby that relaxes you after a busy day?"),
        ConversationScenario("questions", "Asking questions", "Communication", "alexia", EnglishLevel.BEGINNER, "Practice open-ended questions using what, why, how, and when.", "Imagine we just met at a workshop. Ask me two friendly questions to get to know me."),
        ConversationScenario("meeting", "Meeting new people", "Social", "alexia", EnglishLevel.INTERMEDIATE, "Start a friendly, respectful conversation in a new group setting.", "We are standing at a community learning event. How would you say hello and start chatting?"),
        ConversationScenario("customers", "Talking to customers", "Business", "emma", EnglishLevel.INTERMEDIATE, "Greet a customer warmly, listen to their need, and offer helpful options.", "Welcome to the store! I'm looking for a laptop for online classes. How would you help me?"),
        ConversationScenario("business", "Discussing business", "Business", "emma", EnglishLevel.ADVANCED, "Summarize a project update, timeline, and next steps concisely.", "Walk me through a small business idea or project you are working on in 3 sentences."),
        ConversationScenario("presentations", "Making presentations", "Public Speaking", "emma", EnglishLevel.ADVANCED, "Open a talk with a strong hook, signposting, and clear takeaway.", "Give me a 30-second opening line for a presentation about learning new skills."),
        ConversationScenario("opinions", "Giving opinions", "Communication", "alexia", EnglishLevel.INTERMEDIATE, "Express a personal viewpoint politely using 'In my view' and 'I believe'.", "Do you think daily 15-minute practice beats one long weekend session? Share your opinion."),
        ConversationScenario("ideas", "Explaining ideas", "Critical Thinking", "maya", EnglishLevel.INTERMEDIATE, "Structure complex thoughts into problem, idea, and example.", "Explain a useful habit you want to build and why it matters to you."),
        ConversationScenario("help", "Asking for help", "Everyday", "sarah", EnglishLevel.BEGINNER, "Make polite requests using 'Could you please...' and 'Would you mind...'", "Imagine you are lost near a metro station. How would you politely ask for directions?"),
        ConversationScenario("misunderstandings", "Handling misunderstandings", "Social", "alexia", EnglishLevel.INTERMEDIATE, "Clarify confusion calmly without blaming or escalating tone.", "Suppose a friend thinks you cancelled dinner carelessly, but you were stuck in traffic. What would you say?"),
        ConversationScenario("professional", "Professional conversations", "Business", "emma", EnglishLevel.ADVANCED, "Handle interview answers, salary expectations, or stakeholder feedback with poise.", "Tell me about a challenge you solved recently and what you learned from it."),
        ConversationScenario("shopping", "Shopping conversations", "Everyday", "sarah", EnglishLevel.BEGINNER, "Ask about sizes, prices, discounts, and return policies politely in a store.", "Welcome to our clothing store! Are you looking for anything special today?"),
        ConversationScenario("travel", "Travel conversations", "Everyday", "alexia", EnglishLevel.INTERMEDIATE, "Check in at an airport or hotel, ask for directions, and resolve travel hiccups calmly.", "Hello! Welcome to the airport check-in counter. May I see your booking confirmation and ID, please?")
    )

    val accentComparisonItems: List<AccentComparisonItem> = listOf(
        AccentComparisonItem(
            id = "ac_water",
            category = "Everyday Words",
            text = "Could you please bring a glass of water after the meeting?",
            hindiMeaning = "क्या आप मीटिंग के बाद कृपया एक गिलास पानी ला सकते हैं?",
            focusWords = "water • please • meeting",
            accentNotes = mapOf(
                AccentOption.INDIAN to "Clear 't' in water and meeting; steady syllable rhythm across 'Could-you-please'.",
                AccentOption.BRITISH to "Non-rhotic 'wah-tuh'; rounded vowel in 'glass' (glahss); soft drop at sentence end.",
                AccentOption.AMERICAN to "Soft flap 'wah-der' and 'mee-ding'; strong rhotic 'r' in water and after.",
                AccentOption.AUSTRALIAN to "Brighter vowel in 'glass' and 'after'; gentle flowing rise on 'meeting?'.",
                AccentOption.NEUTRAL to "Even pacing, crisp consonants, easy-to-follow global stress on 'water' and 'meeting'."
            )
        ),
        AccentComparisonItem(
            id = "ac_schedule",
            category = "Workplace",
            text = "Let us review the schedule before our morning presentation.",
            hindiMeaning = "चलिए अपनी सुबह की प्रेजेंटेशन से पहले शेड्यूल देख लेते हैं।",
            focusWords = "schedule • review • presentation",
            accentNotes = mapOf(
                AccentOption.INDIAN to "Pronounced 'sheh-dyool' with clear syllable stress in 'pre-sen-TAY-shun'.",
                AccentOption.BRITISH to "Commonly 'SHED-yool'; crisp 'review' with subtle falling pitch.",
                AccentOption.AMERICAN to "Pronounced 'SKED-jool'; clear 'r' in 'our morning'.",
                AccentOption.AUSTRALIAN to "'SHED-yool' with relaxed linking between 'before our'.",
                AccentOption.NEUTRAL to "Clear pause after 'schedule'; articulate 't' in 'presentation'."
            )
        ),
        AccentComparisonItem(
            id = "ac_confidence",
            category = "Self-Expression",
            text = "I speak clearly, calmly, and with growing confidence every day.",
            hindiMeaning = "मैं हर दिन साफ़, शांत और बढ़ते आत्मविश्वास के साथ बोलता/बोलती हूँ।",
            focusWords = "clearly • calmly • confidence",
            accentNotes = mapOf(
                AccentOption.INDIAN to "Even cadence on 'clea-rly, cal-mly'; clear emphasis on 'CON-fi-dence'.",
                AccentOption.BRITISH to "Long 'a' in 'calmly' (CAHM-lee); smooth trailing 'r' in 'clearly'.",
                AccentOption.AMERICAN to "Pronounced 'r' in 'clearly' and 'every'; slightly brighter 'confidence'.",
                AccentOption.AUSTRALIAN to "Connected rhythm across 'clearly, calmly'; warm rising mid-clause tone.",
                AccentOption.NEUTRAL to "Deliberate pauses at commas for maximum listener comprehension."
            )
        ),
        AccentComparisonItem(
            id = "ac_customer",
            category = "Customer Care",
            text = "Thank you for your patience. I would be happy to explain this feature.",
            hindiMeaning = "आपके धैर्य के लिए धन्यवाद। मुझे यह फ़ीचर समझाने में खुशी होगी।",
            focusWords = "patience • happy • feature",
            accentNotes = mapOf(
                AccentOption.INDIAN to "Distinct 'th' softened slightly; clear warmth on 'happy to explain'.",
                AccentOption.BRITISH to "Crisp 't' in 'patience'; light 'feature' without hard ending 'r'.",
                AccentOption.AMERICAN to "Smooth 'fee-chur' with strong final 'r'; open vowel in 'happy'.",
                AccentOption.AUSTRALIAN to "Friendly upward warmth on 'patience'; crisp ending on 'feature'.",
                AccentOption.NEUTRAL to "Polite measured tempo ideal for international customer support."
            )
        ),
        AccentComparisonItem(
            id = "ac_learning",
            category = "Daily Practice",
            text = "Practice turns hesitation into natural, fluent communication.",
            hindiMeaning = "अभ्यास हिचकिचाहट को स्वाभाविक और धाराप्रवाह बातचीत में बदल देता है।",
            focusWords = "hesitation • natural • communication",
            accentNotes = mapOf(
                AccentOption.INDIAN to "Distinct syllables in 'com-mu-ni-CA-tion'; steady weight on 'natural'.",
                AccentOption.BRITISH to "'NAT-chruhl' and smooth vowel glide in 'hesitation'.",
                AccentOption.AMERICAN to "Rhotic ending in 'natural' and fast flap inside 'hesitation'.",
                AccentOption.AUSTRALIAN to "Light blended consonants with expressive emphasis on 'fluent'.",
                AccentOption.NEUTRAL to "Clean separation between 'natural' and 'fluent' for high clarity."
            )
        )
    )

    val lessons: List<LessonContent> = listOf(
        // ENGLISH ACADEMY — BEGINNER
        LessonContent(
            id = "eng_beg_sounds",
            academy = AcademyType.ENGLISH,
            level = EnglishLevel.BEGINNER,
            skillTag = "Sounds & Spelling",
            title = "Alphabet & Vowel Sounds",
            durationMinutes = 8,
            tutorId = "sarah",
            explanation = "English vowels (A, E, I, O, U) can make a short sound (cat, pen, sit) or a long sound (cake, see, kite). Listening to the vowel length prevents spelling mistakes.",
            hindiExplanation = "इंग्लिश में 5 vowels (A, E, I, O, U) होते हैं। हर vowel की दो आवाज़ें होती हैं: छोटी आवाज़ (cat, sit) और लंबी आवाज़ (cake, kite)।",
            examples = listOf(
                "ship vs sheep" to "Short 'i' (शिप - जहाज़) vs long 'ee' (शीप - भेड़)",
                "pen vs pain" to "Short 'e' (पेन - कलम) vs long 'ay' (पेन - दर्द)",
                "cap vs cape" to "Final silent 'e' makes the 'a' sound longer"
            ),
            practicePrompt = "Say these pairs slowly: 'ship / sheep', 'full / fool', 'bit / beat'. Which pair feels trickier?",
            sampleAnswer = "I hear a short sound in 'ship' and a longer sound in 'sheep'.",
            commonMistake = "I saw a big sheep on the ocean.",
            correctionExplanation = "'Sheep' is the animal (भेड़). For a boat on the ocean, use the short vowel word 'ship' (जहाज़).",
            revisionQuestion = "Which word has the LONG vowel sound?",
            revisionOptions = listOf("sit", "seat", "set", "sat"),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "eng_beg_sentences",
            academy = AcademyType.ENGLISH,
            level = EnglishLevel.BEGINNER,
            skillTag = "Grammar",
            title = "Simple Sentence Structure (S-V-O)",
            durationMinutes = 10,
            tutorId = "sarah",
            explanation = "Unlike Hindi (Subject–Object–Verb), basic English follows Subject + Verb + Object. Putting the action verb right after the subject makes your speech instantly clear.",
            hindiExplanation = "हिंदी में क्रिया अंत में आती है ('मैं इंग्लिश सीखता हूँ'), लेकिन इंग्लिश में Subject + Verb + Object का क्रम होता है ('I learn English').",
            examples = listOf(
                "I drink tea every morning." to "Subject (I) + Verb (drink) + Object (tea)",
                "She teaches English online." to "Add -s to the verb for he / she / it",
                "They practice speaking daily." to "Plural subjects keep the base verb"
            ),
            practicePrompt = "Write two simple sentences about your morning routine using Subject + Verb + Object.",
            sampleAnswer = "I wake up early. I drink warm water and read the news.",
            commonMistake = "I daily English practice.",
            correctionExplanation = "Put the verb right after 'I' and place time words like 'daily' at the end: 'I practice English daily.'",
            revisionQuestion = "Choose the correct English sentence order:",
            revisionOptions = listOf(
                "She books reads daily.",
                "She reads books daily.",
                "Reads she daily books.",
                "Daily books she reads."
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "eng_beg_vocab",
            academy = AcademyType.ENGLISH,
            level = EnglishLevel.BEGINNER,
            skillTag = "Vocabulary",
            title = "Everyday Greetings & Polite Phrases",
            durationMinutes = 7,
            tutorId = "sarah",
            explanation = "Natural greetings create an immediate positive impression. Instead of repeating only 'Good morning', match your greeting to the context and add politeness words like 'could' and 'thank you'.",
            hindiExplanation = "सिर्फ 'Hi' या 'Please' के बजाय 'Could you please help me?' या 'Nice to meet you' बोलने से आपकी इंग्लिश विनम्र और प्राकृतिक लगती है।",
            examples = listOf(
                "Could you please repeat that?" to "Polite way to ask someone to speak again",
                "I appreciate your time." to "Warm professional thank-you",
                "How has your day been?" to "Friendlier alternative to 'How are you?'"
            ),
            practicePrompt = "Turn this direct line into a polite request: 'Tell me the time.'",
            sampleAnswer = "Excuse me, could you please tell me the time?",
            commonMistake = "Tell me again. I didn't understand.",
            correctionExplanation = "Soften the tone with 'Sorry' and 'could you': 'Sorry, could you say that again a little more slowly?'",
            revisionQuestion = "Which phrase is the MOST polite in a workplace?",
            revisionOptions = listOf(
                "Give me that file.",
                "Send it fast.",
                "Could you please share that file when convenient?",
                "I need the file now."
            ),
            correctOptionIndex = 2
        ),
        LessonContent(
            id = "eng_beg_reading",
            academy = AcademyType.ENGLISH,
            level = EnglishLevel.BEGINNER,
            skillTag = "Reading",
            title = "Reading Short Passages with Rhythm",
            durationMinutes = 9,
            tutorId = "sarah",
            explanation = "Reading smoothly means grouping words into meaningful chunks and pausing briefly at commas and periods rather than stopping after every single word.",
            hindiExplanation = "हर शब्द के बाद रुकने के बजाय छोटे समूहों (phrases) में पढ़ें और comma/full stop पर हल्का विराम लें।",
            examples = listOf(
                "Every morning, / I spend fifteen minutes / reading aloud." to "Slash (/) marks a tiny breath pause",
                "Small steps / lead to / lasting confidence." to "Stress the key nouns and verbs"
            ),
            practicePrompt = "Read aloud slowly: 'Riya lives in Pune. Every evening, she practices English with a friend for ten minutes.'",
            sampleAnswer = "Riya lives in Pune. (pause) Every evening, (pause) she practices English.",
            commonMistake = "Riya... lives... in... Pune... every... evening...",
            correctionExplanation = "Connect short words ('lives in', 'with a') smoothly so the listener follows the full idea effortlessly.",
            revisionQuestion = "Where should you take the longest pause while reading?",
            revisionOptions = listOf("Between every word", "At a period (.)", "After 'the'", "Never pause"),
            correctOptionIndex = 1
        ),
        // ENGLISH ACADEMY — INTERMEDIATE
        LessonContent(
            id = "eng_int_tenses",
            academy = AcademyType.ENGLISH,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Grammar",
            title = "Mastering Past Simple vs Present Perfect",
            durationMinutes = 12,
            tutorId = "sarah",
            explanation = "Use Past Simple for finished actions with a specific time ('yesterday', 'last year'). Use Present Perfect ('have/has + V3') when the result matters now or time is unspecified.",
            hindiExplanation = "निश्चित बीते समय के लिए Past Simple ('I visited Delhi last week') और अनुभव या वर्तमान असर के लिए Present Perfect ('I have visited Delhi twice') का उपयोग करें।",
            examples = listOf(
                "I finished the report yesterday." to "Specific past time -> Past Simple",
                "I have finished the report." to "Completed with present relevance -> Present Perfect",
                "She has lived here since 2022." to "Started in past, continues now"
            ),
            practicePrompt = "Write one sentence about what you did yesterday and one about a skill you have learned recently.",
            sampleAnswer = "I watched a documentary yesterday. I have learned ten new business words this week.",
            commonMistake = "I have met him yesterday.",
            correctionExplanation = "Never pair 'have + V3' with a finished time word like 'yesterday'. Say: 'I met him yesterday.'",
            revisionQuestion = "Choose the grammatically correct sentence:",
            revisionOptions = listOf(
                "I have completed it last Monday.",
                "I completed it last Monday.",
                "I complete it last Monday.",
                "I am completed it last Monday."
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "eng_int_writing",
            academy = AcademyType.ENGLISH,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Writing",
            title = "Structured Paragraph Writing (P-E-E)",
            durationMinutes = 12,
            tutorId = "sarah",
            explanation = "Clear paragraphs follow Point -> Example -> Explanation. Start with one main idea, prove it with a concrete detail, and close with why it matters.",
            hindiExplanation = "अच्छा पैराग्राफ 3 हिस्सों में लिखें: 1. मुख्य बात (Point), 2. उदाहरण (Example), 3. छोटा निष्कर्ष (Explanation).",
            examples = listOf(
                "Point: Consistent practice beats intensity." to "Clear topic sentence",
                "Example: Studying 15 minutes daily builds memory faster than cramming." to "Concrete proof",
                "Explanation: That is why small routines create confident speakers." to "Ties back to the point"
            ),
            practicePrompt = "Write a 3-sentence paragraph explaining why listening helps improve speaking.",
            sampleAnswer = "Listening builds natural speaking. For instance, hearing native rhythm teaches word stress automatically. As a result, your own sentences sound smoother.",
            commonMistake = "Listening is good and also speaking is good and everyone should practice daily very much.",
            correctionExplanation = "Break long 'and... and...' run-ons into three crisp sentences with connectors like 'For example' and 'Therefore'.",
            revisionQuestion = "What is the purpose of the first sentence of a clear paragraph?",
            revisionOptions = listOf(
                "List random examples",
                "Introduce the single main point",
                "Repeat the closing word",
                "Ask five unrelated questions"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "eng_int_questions",
            academy = AcademyType.ENGLISH,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Speaking",
            title = "Forming Natural Follow-Up Questions",
            durationMinutes = 10,
            tutorId = "alexia",
            explanation = "In English questions, place the auxiliary verb (do/does/did/have/are) before the subject. Strong questions keep conversations engaging without feeling like an interview.",
            hindiExplanation = "सवाल पूछते समय helping verb (do/does/did/are) subject से पहले आता है। जैसे: 'Where do you work?' (न कि 'Where you work?').",
            examples = listOf(
                "What made you choose that career?" to "Open-ended, invites a story",
                "How did you handle that challenge?" to "Shows genuine curiosity",
                "Did you enjoy the workshop?" to "Closed yes/no check-in"
            ),
            practicePrompt = "Fix this question: 'Why you decided to learn English?'",
            sampleAnswer = "Why did you decide to learn English?",
            commonMistake = "Where you are going?",
            correctionExplanation = "Invert the subject and 'are': 'Where are you going?'",
            revisionQuestion = "Choose the correctly formed English question:",
            revisionOptions = listOf(
                "Where you live?",
                "What did you learn today?",
                "Why she left early?",
                "How you made this?"
            ),
            correctOptionIndex = 1
        ),
        // ENGLISH ACADEMY — ADVANCED
        LessonContent(
            id = "eng_adv_fluency",
            academy = AcademyType.ENGLISH,
            level = EnglishLevel.ADVANCED,
            skillTag = "Advanced Speaking",
            title = "Hedging, Nuance & Executive Tone",
            durationMinutes = 14,
            tutorId = "emma",
            explanation = "Advanced speakers replace blunt statements with diplomatic framing ('It appears that...', 'I'd recommend considering...'). This preserves authority while keeping relationships collaborative.",
            hindiExplanation = "एडवांस्ड प्रोफ़ेशनल इंग्लिश में सीधी आलोचना के बजाय संतुलित भाषा का उपयोग होता है, जैसे 'We might consider...' या 'From my perspective...'.",
            examples = listOf(
                "That plan is wrong." to "Upgrade: 'I see a potential risk in this timeline — could we review it?'",
                "You need to explain better." to "Upgrade: 'Could you walk us through that metric in more detail?'"
            ),
            practicePrompt = "Soften this blunt sentence professionally: 'Your idea will fail because it is too expensive.'",
            sampleAnswer = "I appreciate the concept; however, the current budget estimate may make rollout challenging. Could we explore a phased option?",
            commonMistake = "I am telling you directly that your budget is totally wrong.",
            correctionExplanation = "Replace personal blame with objective data and offer a constructive next step.",
            revisionQuestion = "Which sentence sounds most diplomatic in a senior meeting?",
            revisionOptions = listOf(
                "That number makes zero sense.",
                "Stop presenting and fix slide three.",
                "Could we double-check the assumption behind slide three?",
                "Obviously you forgot the Q3 update."
            ),
            correctOptionIndex = 2
        ),
        LessonContent(
            id = "eng_adv_debate",
            academy = AcademyType.ENGLISH,
            level = EnglishLevel.ADVANCED,
            skillTag = "Debates & Rhetoric",
            title = "Structured Opinions & Respectful Rebuttals",
            durationMinutes = 15,
            tutorId = "emma",
            explanation = "Use the Acknowledge -> Pivot -> Evidence pattern in discussions: validate the other speaker's intent, pivot calmly with 'while' or 'however', and anchor your view with a specific example.",
            hindiExplanation = "बहस या ग्रुप डिस्कशन में पहले दूसरे की बात स्वीकारें ('I see your point'), फिर शालीनता से अपना तर्क रखें ('However, evidence suggests...').",
            examples = listOf(
                "While remote work improves flexibility, hybrid teams often accelerate onboarding." to "Balanced contrast using 'While'",
                "That is a fair concern; at the same time, phased testing lowers our risk." to "Acknowledge + pivot"
            ),
            practicePrompt = "Respond respectfully to: 'AI tools make students stop thinking for themselves.'",
            sampleAnswer = "That is a valid concern. However, when learners use AI as a coach to review their own drafts, it actually sharpens critical thinking.",
            commonMistake = "You are completely wrong because AI is only good.",
            correctionExplanation = "Dismissing an opposing viewpoint ends dialogue. Acknowledge a grain of truth before presenting your evidence.",
            revisionQuestion = "Which connector best introduces a respectful contrast?",
            revisionOptions = listOf("Wrongly", "However", "Shut up", "Never"),
            correctOptionIndex = 1
        ),
        // COMMUNICATION ACADEMY
        LessonContent(
            id = "comm_start",
            academy = AcademyType.COMMUNICATION,
            level = EnglishLevel.BEGINNER,
            skillTag = "Conversation",
            title = "Starting Conversations Naturally",
            durationMinutes = 10,
            tutorId = "alexia",
            explanation = "The simplest opener follows Observe -> Comment -> Question: notice something shared in the environment, share a brief warm remark, and ask an easy open question.",
            hindiExplanation = "किसी भी बातचीत की आसान शुरुआत: 1. माहौल देखें, 2. हल्की सकारात्मक बात कहें, 3. एक आसान सवाल पूछें।",
            examples = listOf(
                "This session was really practical. Which tip stood out to you?" to "Shared event opener",
                "Great coffee aroma in here — have you tried their cold brew?" to "Warm casual opener"
            ),
            practicePrompt = "Write one respectful opener you could use on the first day of a course or workshop.",
            sampleAnswer = "Hi, I'm joining this class for the first time. What motivated you to sign up?",
            commonMistake = "Walking in silently and assuming nobody wants to talk.",
            correctionExplanation = "A brief smile and low-pressure question signals openness while still giving the other person full comfort to respond or not.",
            revisionQuestion = "What makes an opening question comfortable for a new acquaintance?",
            revisionOptions = listOf(
                "Asking overly private financial questions",
                "Relating it to the shared context",
                "Speaking continuously for 5 minutes",
                "Pressuring them for immediate contact info"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "comm_boundaries",
            academy = AcademyType.COMMUNICATION,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Empathy & Boundaries",
            title = "Respectful Boundaries, Consent & Rejection",
            durationMinutes = 11,
            tutorId = "alexia",
            explanation = "Healthy relationships rely on clear consent, kindness, and accepting 'no' gracefully. Express boundaries with calm 'I' statements instead of guilt or pressure.",
            hindiExplanation = "स्वस्थ बातचीत में सम्मान और सहमति (consent) सबसे ज़रूरी है। अगर कोई 'नहीं' कहे, तो उसे शांति से स्वीकार करें और अपनी सीमाएं साफ़ रखें।",
            examples = listOf(
                "I appreciate the invite, though I need a quiet evening tonight." to "Kind, firm boundary",
                "Totally understand — no worries at all! Maybe another time." to "Respectful acceptance of rejection"
            ),
            practicePrompt = "How would you politely decline an extra weekend request while keeping goodwill?",
            sampleAnswer = "Thank you for thinking of me. I won't be able to join this weekend, but I hope it goes really well.",
            commonMistake = "Giving excuses out of guilt or repeatedly pressuring someone who already said no.",
            correctionExplanation = "A clear, honest, pressure-free answer builds more trust than guilt or hesitation.",
            revisionQuestion = "What is the healthiest response when someone says 'no' to an invitation?",
            revisionOptions = listOf(
                "Keep asking until they agree",
                "Get upset and ignore them",
                "Accept it calmly and respect their choice",
                "Make them feel guilty"
            ),
            correctOptionIndex = 2
        ),
        LessonContent(
            id = "comm_feedback",
            academy = AcademyType.COMMUNICATION,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Feedback & Groups",
            title = "Giving & Receiving Constructive Feedback",
            durationMinutes = 10,
            tutorId = "alexia",
            explanation = "Use the SBI model (Situation, Behavior, Impact) to share feedback without personal attacks. When receiving feedback, listen fully and thank the speaker before deciding what to apply.",
            hindiExplanation = "फीडबैक देते समय व्यक्ति पर नहीं, स्थिति (Situation), व्यवहार (Behavior) और उसके असर (Impact) पर बात करें।",
            examples = listOf(
                "In today's standup (S), summarizing in 2 bullets (B) helped everyone align quickly (I)." to "Positive specific praise",
                "During the call (S), interrupting twice (B) made it harder to finish the budget review (I)." to "Clear, respectful correction"
            ),
            practicePrompt = "Reframe 'You are always too fast when presenting' into calm SBI feedback.",
            sampleAnswer = "During the demo, the key numbers passed quickly, so I missed the main takeaway. Slowing down on the summary slide would help.",
            commonMistake = "You always rush and nobody can ever understand you.",
            correctionExplanation = "Avoid words like 'always' or 'never' — focus on one observable moment and a helpful suggestion.",
            revisionQuestion = "What does the 'I' stand for in the SBI feedback model?",
            revisionOptions = listOf("Insult", "Impact", "Interruption", "Impatience"),
            correctOptionIndex = 1
        ),
        // PERSONAL DEVELOPMENT ACADEMY
        LessonContent(
            id = "pd_confidence",
            academy = AcademyType.PERSONAL_DEV,
            level = EnglishLevel.BEGINNER,
            skillTag = "Confidence",
            title = "Building Real Confidence Through Evidence",
            durationMinutes = 9,
            tutorId = "maya",
            explanation = "Lasting confidence comes from keeping small promises to yourself—not from comparing yourself to others. Track completed actions instead of chasing perfection.",
            hindiExplanation = "असली आत्मविश्वास दूसरों से तुलना करने से नहीं, बल्कि खुद से किए छोटे वादे निभाने से आता है।",
            examples = listOf(
                "Evidence log: 'I spoke English aloud for 5 minutes today.'" to "Fact-based confidence",
                "Growth mindset: 'I haven't mastered tenses yet' instead of 'I am bad at English.'" to "Realistic self-talk"
            ),
            practicePrompt = "Write one small promise you can definitely complete in the next 24 hours.",
            sampleAnswer = "I will complete one 8-minute speaking drill and write down three new vocabulary words.",
            commonMistake = "I will become perfectly fluent in 7 days or I give up.",
            correctionExplanation = "Extreme deadlines trigger burnout. Steady 15-minute daily action creates real momentum.",
            revisionQuestion = "Which mindset strengthens long-term self-confidence?",
            revisionOptions = listOf(
                "Comparing your day 1 to someone else's year 5",
                "Tracking small daily promises you keep",
                "Waiting until you never make mistakes",
                "Avoiding every new challenge"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "pd_eq",
            academy = AcademyType.PERSONAL_DEV,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Emotional Intelligence",
            title = "Pause, Name & Choose: Emotional Control",
            durationMinutes = 11,
            tutorId = "maya",
            explanation = "When stressed or frustrated, naming the exact emotion ('I feel overwhelmed because of the deadline') lowers reactivity and helps you pick a calm next step.",
            hindiExplanation = "तनाव के समय तुरंत प्रतिक्रिया देने से पहले एक गहरी सांस लें, भावना का नाम लें, और फिर सोच-समझकर जवाब दें।",
            examples = listOf(
                "Trigger -> 3-second breath -> Name feeling -> Calm response." to "Core EQ loop",
                "'I need ten minutes to review this clearly before I reply.'" to "Emotionally intelligent pause"
            ),
            practicePrompt = "Describe a recent minor stress and how a 3-second pause could have helped.",
            sampleAnswer = "When I received urgent feedback, I felt rushed. Pausing helped me read carefully and answer constructively.",
            commonMistake = "Sending an angry message immediately before cooling down.",
            correctionExplanation = "Delayed replies protect trust and prevent unnecessary conflict.",
            revisionQuestion = "What is the first step in responding calmly under pressure?",
            revisionOptions = listOf(
                "React immediately",
                "Blame someone else",
                "Take a brief pause and breathe",
                "Ignore the issue forever"
            ),
            correctOptionIndex = 2
        ),
        LessonContent(
            id = "pd_time",
            academy = AcademyType.PERSONAL_DEV,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Time & Decisions",
            title = "Prioritizing with the Urgent vs Important Grid",
            durationMinutes = 10,
            tutorId = "maya",
            explanation = "Separate urgent noise from genuinely important growth work. Protecting even 20 focused minutes each day for learning prevents long-term stagnation.",
            hindiExplanation = "हर ज़रूरी दिखने वाला काम महत्वपूर्ण नहीं होता। रोज़ के 20 मिनट अपनी स्किल्स बढ़ाने के लिए अलग रखें।",
            examples = listOf(
                "Important + Not Urgent: Daily English practice & planning." to "Highest long-term reward",
                "Urgent + Not Important: Non-essential notifications." to "Minimize or batch"
            ),
            practicePrompt = "Name one important non-urgent activity you want to schedule this week.",
            sampleAnswer = "I will schedule 20 minutes every morning at 8 AM for speaking and listening practice.",
            commonMistake = "Checking phone notifications all day and saying 'I have no time to learn.'",
            correctionExplanation = "Time is protected by clear calendar blocks, not leftover energy at midnight.",
            revisionQuestion = "Which quadrant builds the biggest future growth?",
            revisionOptions = listOf(
                "Important and Not Urgent",
                "Not Important and Urgent",
                "Not Important and Not Urgent",
                "Random distractions"
            ),
            correctOptionIndex = 0
        ),
        // BUSINESS ACADEMY
        LessonContent(
            id = "biz_customer",
            academy = AcademyType.BUSINESS,
            level = EnglishLevel.BEGINNER,
            skillTag = "Customer Care",
            title = "Retail & Customer Handling Excellence",
            durationMinutes = 10,
            tutorId = "emma",
            explanation = "Great customer service uses the L.E.A.P. flow: Listen carefully, Empathize warmly, Ask one clarifying question, and Present the clearest solution.",
            hindiExplanation = "कस्टमर से बात करने का L.E.A.P. नियम: ध्यान से सुनें, समझदारी दिखाएं, ज़रूरी सवाल पूछें, और साफ़ समाधान दें।",
            examples = listOf(
                "Thank you for pointing that out — let me check the best option for you." to "Calm ownership",
                "Are you looking for everyday home use or travel durability?" to "Helpful clarifying question"
            ),
            practicePrompt = "A customer says, 'This item feels expensive.' Write a respectful value-focused response.",
            sampleAnswer = "I understand wanting strong value. This model includes a two-year warranty and lower upkeep, which saves cost over time. Would you like to compare it with our budget option?",
            commonMistake = "It is not expensive, good things always cost money.",
            correctionExplanation = "Argue less, clarify budget needs, and offer an honest comparison.",
            revisionQuestion = "What builds immediate trust when a customer raises a concern?",
            revisionOptions = listOf(
                "Interrupting them quickly",
                "Listening and acknowledging their concern",
                "Blaming another department",
                "Pressuring them to buy now"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "biz_interview",
            academy = AcademyType.BUSINESS,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Interviews",
            title = "Answering Interviews with the STAR Method",
            durationMinutes = 13,
            tutorId = "emma",
            explanation = "Structure behavioral interview answers with Situation, Task, Action, and Result so interviewers hear your exact contribution and outcome.",
            hindiExplanation = "इंटरव्यू में कहानी की तरह भटकने के बजाय STAR में जवाब दें: Situation, Task, Action (आपने क्या किया), और Result (नतीजा क्या रहा)।",
            examples = listOf(
                "Situation & Task: Our shop had frequent checkout delays during peak hours." to "Set context in 1 sentence",
                "Action & Result: I pre-tagged top items and cut average wait time noticeably." to "Highlight concrete action"
            ),
            practicePrompt = "Write a short 3-sentence STAR answer about helping a teammate or customer.",
            sampleAnswer = "During a busy festival week, a customer needed a gift wrapped urgently. I prioritized their order while informing the next guest politely. Both customers left smiling and thanked our team.",
            commonMistake = "We did a lot of teamwork and everything was nice.",
            correctionExplanation = "Use 'I' to clarify your specific role and share a concrete outcome.",
            revisionQuestion = "What does the 'A' in STAR stand for?",
            revisionOptions = listOf("Apology", "Action", "Assumption", "Argument"),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "biz_email",
            academy = AcademyType.BUSINESS,
            level = EnglishLevel.ADVANCED,
            skillTag = "Business Writing",
            title = "Crisp Professional Emails & Proposals",
            durationMinutes = 12,
            tutorId = "emma",
            explanation = "Busy professionals scan emails in seconds. Use an informative subject line, put the request in sentence one, use 2–3 short bullets, and end with a clear call to action.",
            hindiExplanation = "प्रोफ़ेशनल ईमेल में विषय (Subject) साफ़ रखें, मुख्य बात पहली लाइन में लिखें, और अंत में स्पष्ट अगला कदम बताएं।",
            examples = listOf(
                "Subject: Q1 Proposal Review – Feedback Needed by Thursday" to "Clear deadline & topic",
                "Action requested: Please confirm if Option B fits your team's schedule." to "Unambiguous next step"
            ),
            practicePrompt = "Rewrite a vague email subject 'Hi / Urgent' into a clear professional subject line.",
            sampleAnswer = "Invoice #204 Clarification – Confirmation Requested by Friday",
            commonMistake = "Kindly do the needful asap.",
            correctionExplanation = "Replace outdated vague phrasing with exact action + deadline: 'Please approve the attached quote by 5 PM tomorrow.'",
            revisionQuestion = "Where should your main request appear in a professional email?",
            revisionOptions = listOf(
                "Hidden at the very bottom",
                "In the first one or two sentences",
                "Inside a huge wall of text",
                "Nowhere — let the reader guess"
            ),
            correctOptionIndex = 1
        )
    ) + LoveGuruContent.lessons

    val assessmentQuestions: List<AssessmentQuestion> = listOf(
        AssessmentQuestion(
            id = "q_grammar",
            skillName = "Grammar",
            prompt = "Choose the correct sentence:",
            hindiHint = "सही tense चुनें",
            options = listOf(
                "She go to office every day.",
                "She goes to the office every day.",
                "She going to office everyday.",
                "She gone to the office daily."
            ),
            correctIndex = 1
        ),
        AssessmentQuestion(
            id = "q_vocab",
            skillName = "Vocabulary",
            prompt = "Which word best replaces 'very tired'?",
            hindiHint = "'बहुत थका हुआ' के लिए बेहतर शब्द",
            options = listOf("Exhausted", "Excited", "Polite", "Curious"),
            correctIndex = 0
        ),
        AssessmentQuestion(
            id = "q_reading",
            skillName = "Reading",
            prompt = "'Although it rained heavily, Maya reached the seminar early.' What happened?",
            hindiHint = "वाक्य का सही अर्थ चुनें",
            options = listOf(
                "Maya cancelled the seminar.",
                "Maya arrived early despite the rain.",
                "It was sunny all day.",
                "Maya arrived very late."
            ),
            correctIndex = 1
        ),
        AssessmentQuestion(
            id = "q_writing",
            skillName = "Writing",
            prompt = "Which email closing is most appropriate for a new client?",
            hindiHint = "क्लाइंट के लिए प्रोफ़ेशनल अंत",
            options = listOf("Bye bro", "Later!", "Best regards,", "See ya soon!!"),
            correctIndex = 2
        ),
        AssessmentQuestion(
            id = "q_listening",
            skillName = "Listening",
            prompt = "If someone says 'Could you run that by me again?', what do they mean?",
            hindiHint = "इस idiom का मतलब क्या है?",
            options = listOf(
                "Please jog around the room.",
                "Please repeat or explain it again.",
                "Please cancel the meeting.",
                "Please speak faster."
            ),
            correctIndex = 1
        ),
        AssessmentQuestion(
            id = "q_pronunciation",
            skillName = "Pronunciation",
            prompt = "Which syllable is stressed in 'communication'?",
            hindiHint = "सही ज़ोर (stress) किस हिस्से पर है?",
            options = listOf("COM-mu-ni-ca-tion", "com-mu-ni-CA-tion", "com-MU-ni-ca-tion", "com-mu-ni-ca-TION"),
            correctIndex = 1
        ),
        AssessmentQuestion(
            id = "q_speaking",
            skillName = "Speaking",
            prompt = "What is the most natural polite way to disagree in English?",
            hindiHint = "असहमत होने का शालीन तरीका",
            options = listOf(
                "You are completely wrong.",
                "I see your point, though I view it slightly differently.",
                "That makes no sense.",
                "Don't talk about this."
            ),
            correctIndex = 1
        ),
        AssessmentQuestion(
            id = "q_conversation",
            skillName = "Conversation",
            prompt = "Which question keeps a friendly conversation flowing best?",
            hindiHint = "बातचीत आगे बढ़ाने वाला सवाल",
            options = listOf(
                "Do you work? Yes or no?",
                "What project are you most excited about right now?",
                "Are you done talking?",
                "Why are you quiet?"
            ),
            correctIndex = 1
        ),
        AssessmentQuestion(
            id = "q_communication",
            skillName = "Communication",
            prompt = "When someone politely says 'no' to your invite, what shows high emotional intelligence?",
            hindiHint = "सम्मानजनक प्रतिक्रिया चुनें",
            options = listOf(
                "Pushing them three more times",
                "Accepting gracefully and respecting their boundary",
                "Complaining to mutual friends",
                "Giving them the silent treatment"
            ),
            correctIndex = 1
        ),
        AssessmentQuestion(
            id = "q_presentation",
            skillName = "Presentation",
            prompt = "How should a strong 2-minute presentation open?",
            hindiHint = "प्रेजेंटेशन की प्रभावी शुरुआत",
            options = listOf(
                "Apologize for being unprepared",
                "Read every word of a crowded slide",
                "Share a clear hook and one-line main takeaway",
                "Skip straight to Q&A"
            ),
            correctIndex = 2
        )
    )
}
