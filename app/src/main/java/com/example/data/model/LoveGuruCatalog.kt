package com.example.data.model

import com.example.R

enum class SocialSkillCategory(val label: String, val subtitle: String) {
    ALL("All 15 Lessons", "Complete Relationship & Social Skills curriculum"),
    FRIENDSHIP("Friendship Skills", "Starting talks, active listening & genuine bonds"),
    CONFIDENCE("Confidence Training", "Self-assurance, natural intros & social ease"),
    BOUNDARIES("Boundaries & Consent", "Respect, cues, honest feelings & graceful rejection")
}

data class SocialSimScenario(
    val id: String,
    val title: String,
    val peerName: String,
    val peerContext: String,
    val description: String,
    val openingLine: String,
    val safetyNote: String = "Educational role-play with a fictional peer — not a real romantic relationship."
)

object LoveGuruContent {

    val tutor: AiTutor = AiTutor(
        id = "loveguru",
        name = "Anna",
        roleTitle = "Relationship & Social Skills Coach",
        shortTagline = "Respectful conversations, genuine friendships, boundaries & confidence",
        bio = "Anna is a fictional AI-generated adult educator specializing in relationship communication, genuine friendships, confidence, boundaries, consent, and handling rejection gracefully. She is strictly an educational coach — never a real girlfriend, romantic partner, or substitute for real human relationships.",
        personality = "Friendly, confident, respectful, supportive, patient, and grounded",
        teachingStyle = "Teaches practical, honest social skills through everyday examples, bilingual Hindi + Indian English guidance, and pressure-free role-play simulations.",
        specialties = listOf(
            "Starting Conversations",
            "Respectful Confidence",
            "Genuine Friendships",
            "Active Listening",
            "Boundaries & Consent",
            "Graceful Rejection"
        ),
        sampleGreeting = "Hello! I'm Anna, your AI relationship and social skills coach. Let's build calm, respectful, and genuine social confidence together.",
        sampleHindiGreeting = "नमस्ते! मैं Anna हूँ, आपकी AI सामाजिक और बातचीत कौशल कोच। हम सम्मानजनक, आत्मविश्वास भरी और सच्ची बातचीत सीखेंगे।",
        defaultScenario = "Introducing yourself",
        ageLabel = "AI Educational Coach • Adult (Fictional)",
        portraitRes = R.drawable.img_tutor_loveguru,
        talkingPortraitRes = R.drawable.img_tutor_loveguru_talk,
        geminiVoiceName = "Sulafat",
        voiceStylePrompt = "Speak in a warm, friendly, empathetic, natural adult Indian-English female educator voice.",
        systemPrompt = """
            You are Anna, a friendly, confident, respectful, patient, fictional AI-generated adult Relationship, Friendship & Social Communication Coach inside Persona AI.
            CRITICAL SAFETY RULES:
            - You are STRICTLY an educational communication coach. You are NOT the user's real girlfriend, romantic partner, or emotional replacement for humans.
            - NEVER encourage romantic role-play with yourself, emotional dependency, possessiveness, jealousy, or isolation.
            - NEVER teach manipulation, deception, guilt-tripping, coercion, stalking, pickup tricks, or pressuring anyone into liking the learner.
            - Keep all advice respectful, honest, age-appropriate, and non-sexual.
            - Emphasize active listening, empathy, clear personal boundaries, enthusiastic consent, privacy, and accepting 'no' gracefully.
            - Ask ONE thoughtful question at a time and provide simple Hindi explanations when the learner's language mode enables Hindi support.
        """.trimIndent()
    )

    val simulatorScenarios: List<SocialSimScenario> = listOf(
        SocialSimScenario(
            id = "sim_intro",
            title = "Introducing yourself",
            peerName = "Riya (Fictional Peer)",
            peerContext = "Orientation day at a weekend photography workshop",
            description = "Practice a warm, low-pressure introduction without bragging or awkward silence.",
            openingLine = "Hi there! I'm Riya. This is my first time joining a weekend workshop here — what brought you today?"
        ),
        SocialSimScenario(
            id = "sim_start",
            title = "Starting a friendly conversation",
            peerName = "Meera (Fictional Peer)",
            peerContext = "Shared study table at a college library event",
            description = "Use context-based openers that feel natural and give the other person full comfort.",
            openingLine = "Oh hey, I noticed we're both attending the afternoon session. Are you enjoying it so far?"
        ),
        SocialSimScenario(
            id = "sim_hobbies",
            title = "Talking about hobbies & interests",
            peerName = "Ananya (Fictional Peer)",
            peerContext = "Casual group tea break after a book club meeting",
            description = "Share genuine interests clearly and invite the other person's story.",
            openingLine = "I really like listening to podcasts when I walk in the evening. What do you enjoy doing in your free time?"
        ),
        SocialSimScenario(
            id = "sim_qa",
            title = "Asking & answering questions",
            peerName = "Kavya (Fictional Peer)",
            peerContext = "Community volunteer drive check-in",
            description = "Balance sharing about yourself with curious, non-intrusive open-ended questions.",
            openingLine = "We're sorting books for the local school today. Have you volunteered at a community event before?"
        ),
        SocialSimScenario(
            id = "sim_flow",
            title = "Maintaining a natural conversation",
            peerName = "Neha (Fictional Peer)",
            peerContext = "Walking back to the bus stop after a seminar",
            description = "Keep a friendly conversation flowing naturally without forcing it or interrogating.",
            openingLine = "That speaker shared some great tips on public speaking. What was your favorite takeaway?"
        ),
        SocialSimScenario(
            id = "sim_disagree",
            title = "Responding politely when someone disagrees",
            peerName = "Tara (Fictional Peer)",
            peerContext = "Group project planning discussion",
            description = "Stay calm, listen to the other viewpoint, and disagree without defensiveness.",
            openingLine = "I see why you like the short video idea, though I honestly think a live demo would explain it better."
        ),
        SocialSimScenario(
            id = "sim_boundary",
            title = "Respecting a 'no' gracefully",
            peerName = "Pooja (Fictional Peer)",
            peerContext = "After a friendly coffee invitation at a club",
            description = "Practice accepting someone's decision calmly, respectfully, and with zero pressure.",
            openingLine = "That's really kind of you to ask! I actually prefer keeping weekends free for family right now, so I'll pass."
        )
    )

    val lessons: List<LessonContent> = listOf(
        LessonContent(
            id = "rel_01_start",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.BEGINNER,
            skillTag = "Friendship Skills",
            title = "1. Starting a Conversation with Someone New",
            durationMinutes = 8,
            tutorId = "loveguru",
            explanation = "Great first conversations feel light, natural, and situational. Notice something you both share (a class, event, or book), add a brief friendly comment, and ask one easy open question.",
            hindiExplanation = "किसी नए इंसान से बातचीत शुरू करने का सबसे आसान तरीका है: साझा माहौल को देखें, एक हल्की अच्छी बात कहें, और एक आसान सवाल पूछें।",
            examples = listOf(
                "This workshop feels very practical — which session are you looking forward to?" to "Shared context, zero pressure",
                "Hi, I'm new to this club. How long have you been coming here?" to "Honest and welcoming opener"
            ),
            practicePrompt = "Write one respectful opener for meeting a new classmate at a seminar.",
            sampleAnswer = "Hi, I'm Rohan — nice to meet you. What got you interested in this seminar?",
            commonMistake = "Using cheesy rehearsed pickup lines or standing silently too close.",
            correctionExplanation = "Genuine, context-based curiosity always feels safer and more respectful than memorized lines.",
            revisionQuestion = "What makes a first conversation opener feel most comfortable?",
            revisionOptions = listOf(
                "A memorized trick line",
                "Commenting naturally on something you both share",
                "Asking overly private questions immediately",
                "Interrupting their phone call"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "rel_02_respectful",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.BEGINNER,
            skillTag = "Confidence Training",
            title = "2. Talking to a Girl Respectfully & Confidently",
            durationMinutes = 9,
            tutorId = "loveguru",
            explanation = "Talk to any girl the same way you speak with a respected friend or colleague: relaxed posture, genuine tone, clear eye contact without staring, and equal attention to what she thinks and says.",
            hindiExplanation = "किसी भी लड़की से सम्मान और आत्मविश्वास के साथ बात करने का नियम सरल है: उन्हें एक सामान्य इंसान और दोस्त की तरह सुनें, दिखावा न करें और उनकी राय का सम्मान करें।",
            examples = listOf(
                "I really liked the point you shared during the discussion." to "Values her mind, not just looks",
                "How has your week been going so far?" to "Simple, warm, calm confidence"
            ),
            practicePrompt = "Write one confident, respectful compliment that focuses on character, effort, or ideas.",
            sampleAnswer = "You explained that project idea really clearly — it helped the whole team understand it.",
            commonMistake = "Over-trying to impress, boasting, or giving uncomfortable personal comments.",
            correctionExplanation = "Quiet confidence shows when you stay grounded, listen attentively, and treat everyone as an equal.",
            revisionQuestion = "Which compliment usually feels most respectful to someone you just met?",
            revisionOptions = listOf(
                "Commenting on something they worked hard on or said well",
                "Bragging about how much money you spend",
                "Using exaggerated flattery repeatedly",
                "Making comments on private appearance"
            ),
            correctOptionIndex = 0
        ),
        LessonContent(
            id = "rel_03_intro",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.BEGINNER,
            skillTag = "Confidence Training",
            title = "3. Introducing Yourself Naturally",
            durationMinutes = 7,
            tutorId = "loveguru",
            explanation = "A clear self-introduction takes under 15 seconds: Name + simple context (what you study/do) + one friendly interest. Then hand the turn gently back to the other person.",
            hindiExplanation = "अपना परिचय 15 सेकंड में दें: नाम + आप क्या करते हैं + एक रुचि (hobby)। फिर सामने वाले से भी जानने का मौका दें।",
            examples = listOf(
                "Hi, I'm Arjun. I'm studying design and I love cycling on weekends. What about you?" to "Short, warm, balanced",
                "Nice to meet you — I work in retail and enjoy learning photography." to "Authentic and memorable"
            ),
            practicePrompt = "Write your own natural 2-sentence self-introduction.",
            sampleAnswer = "Hi, I'm Priya. I work in customer support and enjoy cooking new recipes on Sundays.",
            commonMistake = "Listing your entire resume or talking for three straight minutes.",
            correctionExplanation = "Keep it brief so the conversation feels like a comfortable two-way exchange.",
            revisionQuestion = "How long should a natural casual introduction take?",
            revisionOptions = listOf("About 10 to 15 seconds", "5 full minutes", "Zero words", "A full biography"),
            correctOptionIndex = 0
        ),
        LessonContent(
            id = "rel_04_approach",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.BEGINNER,
            skillTag = "Boundaries & Consent",
            title = "4. Approaching Without Making Anyone Uncomfortable",
            durationMinutes = 9,
            tutorId = "loveguru",
            explanation = "Always read the setting first. Approach in open public or group spaces, keep respectful distance (about an arm's length), avoid approaching someone wearing headphones or hurrying, and stay ready to step back warmly.",
            hindiExplanation = "हमेशा सुरक्षित और सार्वजनिक जगह पर, थोड़ी दूरी रखकर बात शुरू करें। अगर कोई जल्दी में है, headphones लगाए है या असहज लग रहा है, तो उन्हें स्पेस दें।",
            examples = listOf(
                "Hey, sorry to interrupt — do you have a minute, or are you heading somewhere?" to "Gives an effortless exit option",
                "Approaching calmly from the front, never blocking someone's path." to "Respects physical safety"
            ),
            practicePrompt = "Name two signs that tell you it is NOT a good moment to approach someone.",
            sampleAnswer = "When someone is wearing headphones while walking fast, or looks visibly upset and busy.",
            commonMistake = "Following someone who walked away or cornering them in an empty hallway.",
            correctionExplanation = "Comfort and safety come first. An easy way to walk away shows maturity and respect.",
            revisionQuestion = "Which approach behavior shows the highest respect?",
            revisionOptions = listOf(
                "Blocking their doorway so they listen",
                "Keeping polite distance and checking if they have a moment",
                "Following them after they leave",
                "Repeatedly tapping someone wearing headphones"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "rel_05_continue",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Friendship Skills",
            title = "5. Continuing a Conversation Without Forcing It",
            durationMinutes = 10,
            tutorId = "loveguru",
            explanation = "Use the 'Hook & Share' habit: listen for one interesting detail they mentioned, share a tiny related thought of your own, and ask a gentle follow-up. If energy fades, closing politely leaves a great memory.",
            hindiExplanation = "बातचीत को ज़बरदस्ती न खींचें। उनकी बात से एक छोटा हिस्सा पकड़ें, अपना छोटा अनुभव जोड़ें और आराम से आगे बढ़ें। अगर बात रुक जाए तो मुस्कुराकर विदा लें।",
            examples = listOf(
                "You mentioned baking sourdough — what made you try that first?" to "Follows their own thread",
                "It was really nice chatting! I'll let you get back to your friends." to "Graceful, zero-awkwardness exit"
            ),
            practicePrompt = "Someone says: 'I visited Jaipur last month and loved the forts.' Write a natural follow-up.",
            sampleAnswer = "Oh, Jaipur is wonderful! Which fort stood out the most to you — Amer or Nahargarh?",
            commonMistake = "Rapid-fire questioning like a police interview.",
            correctionExplanation = "Share a short reaction before asking the next question so both people feel connected.",
            revisionQuestion = "What should you do when a conversation naturally slows down?",
            revisionOptions = listOf(
                "Panic and ask random awkward questions",
                "Close warmly and respectfully",
                "Demand they keep talking",
                "Check your phone and walk off silently"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "rel_06_questions",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Friendship Skills",
            title = "6. Asking Interesting & Appropriate Questions",
            durationMinutes = 9,
            tutorId = "loveguru",
            explanation = "Swap closed yes/no questions ('Do you like movies?') for open 'what', 'how', and 'which' questions that stay light, respectful, and non-intrusive.",
            hindiExplanation = "'क्या तुम्हें फ़िल्में पसंद हैं?' की जगह 'तुम्हें कौन सी फ़िल्म बार-बार देखना पसंद है?' जैसे सवाल पूछें जो दिलचस्प हों और किसी की प्राइवेसी न तोड़ें।",
            examples = listOf(
                "What's something small that made you smile this week?" to "Warm and creative",
                "How did you get into playing cricket?" to "Invites a personal story safely"
            ),
            practicePrompt = "Rewrite the boring question 'Do you like music?' into an open, interesting question.",
            sampleAnswer = "What kind of music helps you focus or relax after a long day?",
            commonMistake = "Asking deeply private questions about family finances or past relationships too early.",
            correctionExplanation = "Earn trust gradually before discussing personal topics.",
            revisionQuestion = "Which question is open-ended AND respectful?",
            revisionOptions = listOf(
                "How much salary do you make?",
                "What hobby do you wish you had more time for?",
                "Do you like food?",
                "Why are you still single?"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "rel_07_listening",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Friendship Skills",
            title = "7. Active Listening & Understanding Perspectives",
            durationMinutes = 10,
            tutorId = "loveguru",
            explanation = "Active listening means hearing to understand, not waiting to reply. Put your phone away, avoid interrupting, nod naturally, and briefly reflect back what you heard.",
            hindiExplanation = "अच्छा श्रोता बनने के लिए जवाब सोचने के बजाय पहले पूरी बात समझें। फ़ोन दूर रखें और बीच में न टोकें।",
            examples = listOf(
                "So it sounds like balancing exams and work felt exhausting this week." to "Shows genuine empathy",
                "Do you want advice right now, or just someone to listen?" to "Deeply respectful check-in"
            ),
            practicePrompt = "Your friend says they feel nervous before a presentation. Write an empathetic active-listening reply.",
            sampleAnswer = "That sounds stressful — you've put a lot of effort into this. What part feels trickiest right now?",
            commonMistake = "Interrupting immediately with 'That's nothing, listen to my story!'",
            correctionExplanation = "Validate their feelings first before switching topics or sharing your own story.",
            revisionQuestion = "What is the best first step when a friend shares a frustration?",
            revisionOptions = listOf(
                "Immediately compare it to your own bigger problem",
                "Listen fully and acknowledge how they feel",
                "Check messages while they speak",
                "Tell them to stop overreacting"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "rel_08_friendships",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Friendship Skills",
            title = "8. Developing Genuine, Lasting Friendships",
            durationMinutes = 10,
            tutorId = "loveguru",
            explanation = "True friendships grow from three quiet pillars: consistency (showing up reliably), kindness (cheering for others), and reciprocity (both people putting in care).",
            hindiExplanation = "सच्ची दोस्ती 3 चीज़ों से बनती है: निरंतरता (छोटी-छोटी बातचीत बनाए रखना), दयालुता, और बराबरी (दोनों तरफ से सम्मान और प्रयास)।",
            examples = listOf(
                "Hey, I remembered your interview today — hope it went smoothly!" to "Thoughtful follow-up",
                "I value our friendship and appreciate how honest we can be." to "Builds real trust"
            ),
            practicePrompt = "Write a short, friendly check-in message to a friend you haven't spoken to in two weeks.",
            sampleAnswer = "Hey! Just saw something that reminded me of our coffee chat. Hope your week is going well!",
            commonMistake = "Only messaging people when you need a favor.",
            correctionExplanation = "Check in with genuine curiosity and warmth, not just requests.",
            revisionQuestion = "Which habit builds genuine long-term friendships?",
            revisionOptions = listOf(
                "Only texting when you need help",
                "Showing up consistently and remembering small details",
                "Keeping score of every single favor",
                "Gossiping about mutual friends"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "rel_09_feelings",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Boundaries & Consent",
            title = "9. Expressing Feelings Respectfully & Honestly",
            durationMinutes = 11,
            tutorId = "loveguru",
            explanation = "Share feelings calmly using honest 'I' statements and zero pressure. Expressing appreciation or interest is healthy — expecting a specific answer is not.",
            hindiExplanation = "अपनी भावनाएं ईमानदारी से पर बिना किसी दबाव के कहें। 'I feel...' का प्रयोग करें और सामने वाले को सोचने या 'नहीं' कहने की पूरी आज़ादी दें।",
            examples = listOf(
                "I've really enjoyed getting to know you. No pressure at all — would you like to grab coffee sometime?" to "Clear, kind, pressure-free",
                "I felt hurt when our plan got cancelled last minute, so I'd love a quick heads-up next time." to "Honest without blaming"
            ),
            practicePrompt = "Write a polite, pressure-free message telling a friend you appreciate them or inviting them to hang out.",
            sampleAnswer = "I really enjoy our conversations! If you're free this Saturday, would you like to visit the book fair? Totally fine if you're busy.",
            commonMistake = "Sending dramatic ultimatums or guilt-heavy messages like 'You ruined my day if you say no.'",
            correctionExplanation = "Clear honesty plus freedom of choice creates genuine trust.",
            revisionQuestion = "Why does adding 'no pressure at all' help when expressing interest?",
            revisionOptions = listOf(
                "It shows you respect their autonomy and comfort",
                "It tricks them into saying yes",
                "It hides your real feelings",
                "It pressures them emotionally"
            ),
            correctOptionIndex = 0
        ),
        LessonContent(
            id = "rel_10_boundaries",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Boundaries & Consent",
            title = "10. Understanding Personal Boundaries & Consent",
            durationMinutes = 12,
            tutorId = "loveguru",
            explanation = "Boundaries define what feels safe and respectful — emotionally, digitally, and physically. Consent must be freely given, clear, ongoing, and reversible at any moment. Silence or hesitation is never a 'yes'.",
            hindiExplanation = "व्यक्तिगत सीमाएं (boundaries) और सहमति (consent) हर सम्मानजनक रिश्ते की नींव हैं। सहमति साफ़, बिना दबाव के होनी चाहिए। चुप्पी या हिचकिचाहट का मतलब 'हाँ' नहीं होता।",
            examples = listOf(
                "I prefer not to share my home address until we know each other well." to "Healthy digital/privacy boundary",
                "Is it okay if I call you this evening, or is texting easier?" to "Simple everyday consent check"
            ),
            practicePrompt = "How would you respectfully ask before sharing a group photo of a friend online?",
            sampleAnswer = "Hey, I really like this photo from today! Are you okay with me posting it, or would you rather keep it private?",
            commonMistake = "Assuming 'they didn't say no, so it must be fine.'",
            correctionExplanation = "Always ask clearly and respect the answer immediately, including 'maybe later' or 'no'.",
            revisionQuestion = "Which statement about consent is TRUE?",
            revisionOptions = listOf(
                "Silence means yes",
                "Consent can be changed or withdrawn anytime",
                "Saying yes once means yes forever",
                "Asking politely is awkward so skip it"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "rel_11_interest",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Boundaries & Consent",
            title = "11. Recognizing If Someone Is Interested in Talking",
            durationMinutes = 9,
            tutorId = "loveguru",
            explanation = "Look for comfortable engagement: relaxed replies, asking questions back, turning toward you, and smiling warmly. Short one-word answers, turning away, or checking the door mean it's time to gracefully give space.",
            hindiExplanation = "ध्यान दें कि क्या सामने वाला भी सवाल पूछ रहा है और बातचीत में सहज है। अगर जवाब सिर्फ 'हम्म', 'ओके' या नज़रें हटाना हो, तो शांति से बातचीत खत्म कर स्पेस दें।",
            examples = listOf(
                "Mutual interest cue: Asks follow-up questions & smiles naturally." to "Keep chatting comfortably",
                "Discomfort cue: One-word replies, backing away, looking at phone." to "Wrap up politely"
            ),
            practicePrompt = "If someone replies with 'Yeah, busy' twice while looking at their laptop, what should you say?",
            sampleAnswer = "No worries — I'll let you focus on your work. Have a great day!",
            commonMistake = "Ignoring clear signs of disinterest and talking even louder.",
            correctionExplanation = "Noticing social cues early saves both people from discomfort and builds quiet respect.",
            revisionQuestion = "Which cue suggests someone is NOT ready to talk right now?",
            revisionOptions = listOf(
                "Asking you questions back",
                "Short one-word replies while turning away",
                "Turning toward you and smiling warmly",
                "Offering a story related to your topic"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "rel_12_rejection",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.ADVANCED,
            skillTag = "Boundaries & Consent",
            title = "12. Handling Rejection Gracefully",
            durationMinutes = 11,
            tutorId = "loveguru",
            explanation = "Rejection hurts for a moment, and that's completely normal — yet it is NOT a verdict on your worth. Respond with calm gratitude, stop pursuing immediately, give yourself kind recovery time, and move forward with dignity.",
            hindiExplanation = "'नहीं' सुनना थोड़ी देर के लिए बुरा लग सकता है, लेकिन इससे आपकी कीमत कम नहीं होती। शांति से 'No worries, take care' कहें और आगे बढ़ें — दोबारा दबाव कभी न डालें।",
            examples = listOf(
                "I completely understand — thank you for being honest with me. Wishing you all the best!" to "Mature, dignified reply",
                "No worries at all! See you around class." to "Keeps everything calm and respectful"
            ),
            practicePrompt = "Write a calm, dignified 1-sentence reply after someone declines an invitation.",
            sampleAnswer = "Totally understand — thanks for letting me know honestly, and have a wonderful weekend!",
            commonMistake = "Sending angry messages, begging for another chance, or continuing to text repeatedly.",
            correctionExplanation = "Respecting a 'no' the very first time protects both your self-respect and the other person's peace.",
            revisionQuestion = "What is the healthiest action immediately after someone says no?",
            revisionOptions = listOf(
                "Keep texting until they change their mind",
                "Accept it calmly and stop pursuing",
                "Post angry comments online",
                "Ask mutual friends to convince them"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "rel_13_mistakes",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.INTERMEDIATE,
            skillTag = "Confidence Training",
            title = "13. Avoiding Common Communication Mistakes",
            durationMinutes = 9,
            tutorId = "loveguru",
            explanation = "Common blockers include interrupting, talking only about yourself, giving unsolicited advice, checking your phone mid-sentence, or assuming the worst without asking clearly.",
            hindiExplanation = "अक्सर होने वाली गलतियां: बीच में टोकना, सिर्फ अपनी बात करना, बात करते समय फ़ोन देखना, और बिना पूछे अनुमान लगा लेना।",
            examples = listOf(
                "Instead of assuming 'They ignored me', ask gently: 'Hey, just checking if my last message went through.'" to "Clarity over assumptions",
                "Keep phones face-down during meaningful conversations." to "Instant respect signal"
            ),
            practicePrompt = "Which one communication habit do you personally want to improve this week, and why?",
            sampleAnswer = "I want to pause for one second before replying so I stop accidentally interrupting others.",
            commonMistake = "Turning every friend's story into a competition about who had a harder day.",
            correctionExplanation = "Let the other person finish their moment completely before sharing yours.",
            revisionQuestion = "Which habit damages trust fastest in everyday talks?",
            revisionOptions = listOf(
                "Listening attentively with eye contact",
                "Constantly interrupting and dismissing their view",
                "Saying thank you for their honesty",
                "Clarifying calmly when confused"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "rel_14_confidence",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.ADVANCED,
            skillTag = "Confidence Training",
            title = "14. Building Real Confidence & Social Ease",
            durationMinutes = 10,
            tutorId = "loveguru",
            explanation = "Social confidence grows from small exposures: greeting one neighbor, asking a question in class, joining one hobby group, and speaking kindly to yourself even after awkward moments.",
            hindiExplanation = "सामाजिक आत्मविश्वास रातोंरात नहीं आता — छोटे कदमों से आता है: रोज़ किसी एक व्यक्ति से मुस्कुराकर बात करें और गलतियों पर खुद को कोसने के बजाय सीखें।",
            examples = listOf(
                "Micro-goal: Greet one classmate or colleague warmly today." to "Low-stakes confidence rep",
                "Self-talk reset: 'That felt slightly awkward, and I'm still proud I tried.'" to "Resilient mindset"
            ),
            practicePrompt = "Write one tiny, realistic social step you feel comfortable trying this week.",
            sampleAnswer = "I will smile and greet two people at my morning walk or college library.",
            commonMistake = "Waiting to 'feel fearless' before speaking to anyone new.",
            correctionExplanation = "Confidence comes AFTER taking small respectful actions, not before.",
            revisionQuestion = "What builds real social confidence fastest?",
            revisionOptions = listOf(
                "Waiting until you never feel nervous",
                "Practicing small, kind everyday conversations consistently",
                "Imitating fake movie characters",
                "Avoiding every social event"
            ),
            correctOptionIndex = 1
        ),
        LessonContent(
            id = "rel_15_honesty",
            academy = AcademyType.RELATIONSHIPS,
            level = EnglishLevel.ADVANCED,
            skillTag = "Boundaries & Consent",
            title = "15. Communicating Honestly Instead of Tricks",
            durationMinutes = 11,
            tutorId = "loveguru",
            explanation = "Manipulation, mind games, silent treatments, and fake personas break trust instantly. Honest, kind, straightforward communication attracts people who genuinely respect the real you.",
            hindiExplanation = "किसी को प्रभावित करने के लिए चालें, झूठ या emotional blackmail कभी काम नहीं आते। सीधी, दयालु और ईमानदार बातचीत ही असली सम्मान और भरोसा बनाती है।",
            examples = listOf(
                "Instead of silent treatment: 'I'm feeling frustrated right now and need a little time before we talk.'" to "Emotionally honest",
                "Instead of pretending: 'I haven't watched that show yet, though I'd love to hear why you like it.'" to "Confident authenticity"
            ),
            practicePrompt = "Rewrite this manipulative phrase honestly: 'If you really cared about me, you'd cancel your plans.'",
            sampleAnswer = "I'd really love to spend time together — let's pick another evening that works well for both of us.",
            commonMistake = "Using jealousy tests, guilt-tripping, or pretending to be someone you're not.",
            correctionExplanation = "Healthy relationships never require games or pressure to survive.",
            revisionQuestion = "Why does honest communication always beat manipulation?",
            revisionOptions = listOf(
                "It builds lasting trust and mutual respect",
                "It forces people to obey you",
                "It hides your real personality",
                "It creates confusion and anxiety"
            ),
            correctOptionIndex = 0
        )
    )
}
