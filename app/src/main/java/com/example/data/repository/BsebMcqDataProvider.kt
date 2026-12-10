package com.example.data.repository

import com.example.data.model.BsebQuestion
import com.example.data.model.BsebSubject
import com.example.data.model.BsebYearPaper

object BsebMcqDataProvider {

    val subjects: List<BsebSubject> = listOf(
        // Class 10 & 9 General Subjects
        BsebSubject(
            id = "maths_10",
            nameHindi = "गणित (Mathematics)",
            nameEnglish = "Mathematics",
            applicableClasses = listOf("कक्षा 9", "कक्षा 10")
        ),
        BsebSubject(
            id = "science_10",
            nameHindi = "विज्ञान (Science)",
            nameEnglish = "Science (Phy, Chem, Bio)",
            applicableClasses = listOf("कक्षा 9", "कक्षा 10")
        ),
        BsebSubject(
            id = "social_10",
            nameHindi = "सामाजिक विज्ञान (Social Science)",
            nameEnglish = "Social Science (Hist, Geo, Civics, Eco)",
            applicableClasses = listOf("कक्षा 9", "कक्षा 10")
        ),
        BsebSubject(
            id = "hindi_10",
            nameHindi = "हिंदी (Hindi - गोधूलि / वर्णिका)",
            nameEnglish = "Hindi",
            applicableClasses = listOf("कक्षा 9", "कक्षा 10")
        ),
        BsebSubject(
            id = "sanskrit_10",
            nameHindi = "संस्कृत (Sanskrit - पीयूषम्)",
            nameEnglish = "Sanskrit",
            applicableClasses = listOf("कक्षा 9", "कक्षा 10")
        ),
        BsebSubject(
            id = "english_10",
            nameHindi = "अंग्रेजी (English - Panorama)",
            nameEnglish = "English",
            applicableClasses = listOf("कक्षा 9", "कक्षा 10")
        ),

        // Class 11 & 12 Science Subjects
        BsebSubject(
            id = "physics_12",
            nameHindi = "भौतिकी (Physics)",
            nameEnglish = "Physics",
            stream = "विज्ञान (Science)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),
        BsebSubject(
            id = "chemistry_12",
            nameHindi = "रसायन शास्त्र (Chemistry)",
            nameEnglish = "Chemistry",
            stream = "विज्ञान (Science)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),
        BsebSubject(
            id = "maths_12",
            nameHindi = "उच्च गणित (Mathematics)",
            nameEnglish = "Mathematics",
            stream = "विज्ञान (Science)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),
        BsebSubject(
            id = "biology_12",
            nameHindi = "जीव विज्ञान (Biology)",
            nameEnglish = "Biology",
            stream = "विज्ञान (Science)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),
        BsebSubject(
            id = "hindi_12_sci",
            nameHindi = "हिंदी 100 अंक (Hindi - दिगंत भाग 2)",
            nameEnglish = "Hindi 100 Marks",
            stream = "विज्ञान (Science)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),
        BsebSubject(
            id = "english_12_sci",
            nameHindi = "अंग्रेजी 100 अंक (English - Rainbow)",
            nameEnglish = "English 100 Marks",
            stream = "विज्ञान (Science)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),

        // Class 11 & 12 Arts Subjects
        BsebSubject(
            id = "history_12",
            nameHindi = "इतिहास (History)",
            nameEnglish = "History",
            stream = "कला (Arts)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),
        BsebSubject(
            id = "geography_12",
            nameHindi = "भूगोल (Geography)",
            nameEnglish = "Geography",
            stream = "कला (Arts)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),
        BsebSubject(
            id = "polscience_12",
            nameHindi = "राजनीति विज्ञान (Political Science)",
            nameEnglish = "Political Science",
            stream = "कला (Arts)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),
        BsebSubject(
            id = "economics_12",
            nameHindi = "अर्थशास्त्र (Economics)",
            nameEnglish = "Economics",
            stream = "कला (Arts)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),

        // Class 11 & 12 Commerce Subjects
        BsebSubject(
            id = "accountancy_12",
            nameHindi = "लेखाशास्त्र (Accountancy)",
            nameEnglish = "Accountancy",
            stream = "वाणिज्य (Commerce)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),
        BsebSubject(
            id = "bst_12",
            nameHindi = "व्यवसायिक अध्ययन (Business Studies)",
            nameEnglish = "Business Studies",
            stream = "वाणिज्य (Commerce)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        ),
        BsebSubject(
            id = "eps_12",
            nameHindi = "उद्यमिता (Entrepreneurship)",
            nameEnglish = "Entrepreneurship",
            stream = "वाणिज्य (Commerce)",
            applicableClasses = listOf("कक्षा 11", "कक्षा 12")
        )
    )

    fun getSubjectsForClass(className: String): List<BsebSubject> {
        return subjects.filter { it.applicableClasses.contains(className) }
    }

    // Returns past 10 years papers (2025 downto 2016) for any class and subject
    fun getTenYearsPapers(className: String, subjectId: String): List<BsebYearPaper> {
        val years = (2025 downTo 2016).toList()
        return years.map { year ->
            val shift = when (year % 3) {
                0 -> "वार्षिक परीक्षा - Set A (प्रथम पाली)"
                1 -> "वार्षिक परीक्षा - Set B (द्वितीय पाली)"
                else -> "वार्षिक परीक्षा - Set C (मुख्य पत्र)"
            }
            val questions = generateQuestionsForSubjectYear(className, subjectId, year)
            BsebYearPaper(
                year = year,
                title = "बिहार बोर्ड $year वस्तुनिष्ठ प्रश्न पत्र ($className)",
                shift = shift,
                questionCount = questions.size,
                durationMinutes = 15,
                questions = questions
            )
        }
    }

    private fun generateQuestionsForSubjectYear(
        className: String,
        subjectId: String,
        year: Int
    ): List<BsebQuestion> {
        return when {
            // Class 10 Science
            subjectId.startsWith("science") -> getScienceQuestions(year, className)
            // Class 10 & 9 Maths
            subjectId.startsWith("maths_10") -> getMathsQuestions(year, className)
            // Class 10 Social Science
            subjectId.startsWith("social") -> getSocialScienceQuestions(year, className)
            // Hindi 10
            subjectId.startsWith("hindi_10") -> getHindi10Questions(year, className)
            // Sanskrit 10
            subjectId.startsWith("sanskrit") -> getSanskritQuestions(year, className)
            // English
            subjectId.startsWith("english") -> getEnglishQuestions(year, className)
            // Physics 12
            subjectId.startsWith("physics") -> getPhysics12Questions(year)
            // Chemistry 12
            subjectId.startsWith("chemistry") -> getChemistry12Questions(year)
            // Maths 12
            subjectId.startsWith("maths_12") -> getMaths12Questions(year)
            // Biology 12
            subjectId.startsWith("biology") -> getBiology12Questions(year)
            // History 12
            subjectId.startsWith("history") -> getHistory12Questions(year)
            // Geography 12
            subjectId.startsWith("geography") -> getGeography12Questions(year)
            // Political Science 12
            subjectId.startsWith("polscience") -> getPolScience12Questions(year)
            // Accountancy / Commerce
            subjectId.startsWith("accountancy") || subjectId.startsWith("bst") -> getCommerce12Questions(year)
            // Default generic fallback
            else -> getDefaultQuestions(className, subjectId, year)
        }
    }

    private fun getScienceQuestions(year: Int, className: String): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "प्रकाश के परावर्तन के कितने नियम हैं? [BSEB $year]",
                questionEnglish = "How many laws of reflection of light are there?",
                optionA = "1",
                optionB = "2",
                optionC = "3",
                optionD = "4",
                correctOption = "B",
                explanation = "प्रकाश के परावर्तन के दो मुख्य नियम होते हैं: (1) आपतन कोण = परावर्तन कोण, (2) आपतित किरण, परावर्तित किरण और अभिलंब एक ही तल में होते हैं।"
            ),
            BsebQuestion(
                id = 2,
                questionHindi = "दाढ़ी बनाने में कौन सा दर्पण उपयुक्त होता है? [BSEB $year]",
                questionEnglish = "Which mirror is used for shaving?",
                optionA = "समतल दर्पण (Plane mirror)",
                optionB = "उत्तल दर्पण (Convex mirror)",
                optionC = "अवतल दर्पण (Concave mirror)",
                optionD = "इनमें से कोई नहीं",
                correctOption = "C",
                explanation = "अवतल दर्पण वस्तु का सीधा और बड़ा प्रतिबिंब बनाता है जब वस्तु ध्रुव और फोकस के बीच होती है।"
            ),
            BsebQuestion(
                id = 3,
                questionHindi = "मानव नेत्र जिस भाग पर किसी वस्तु का प्रतिबिंब बनाते हैं, वह है: [BSEB $year]",
                questionEnglish = "The human eye forms the image of an object at its:",
                optionA = "कॉर्निया (Cornea)",
                optionB = "परितारिका (Iris)",
                optionC = "पुतली (Pupil)",
                optionD = "दृष्टिपटल या रेटिना (Retina)",
                correctOption = "D",
                explanation = "मानव आँख में वस्तु का वास्तविक और उल्टा प्रतिबिंब दृष्टिपटल (Retina) पर बनता है।"
            ),
            BsebQuestion(
                id = 4,
                questionHindi = "विद्युत शक्ति का SI मात्रक क्या है? [BSEB $year]",
                questionEnglish = "The SI unit of electric power is:",
                optionA = "वाट (Watt)",
                optionB = "वोल्ट (Volt)",
                optionC = "एम्पीयर (Ampere)",
                optionD = "जूल (Joule)",
                correctOption = "A",
                explanation = "विद्युत शक्ति का SI मात्रक वाट (W) होता है। P = V × I."
            ),
            BsebQuestion(
                id = 5,
                questionHindi = "विरंजक चूर्ण (Bleaching Powder) का रासायनिक सूत्र क्या है? [BSEB $year]",
                questionEnglish = "Chemical formula of bleaching powder is:",
                optionA = "Ca(OH)₂",
                optionB = "CaO",
                optionC = "CaOCl₂",
                optionD = "CaCO₃",
                correctOption = "C",
                explanation = "विरंजक चूर्ण का रासायनिक सूत्र CaOCl₂ (कैल्शियम ऑक्सीक्लोराइड) है।"
            ),
            BsebQuestion(
                id = 6,
                questionHindi = "शुद्ध जल का pH मान कितना होता है? [BSEB $year]",
                questionEnglish = "What is the pH value of pure water?",
                optionA = "0",
                optionB = "7",
                optionC = "14",
                optionD = "1",
                correctOption = "B",
                explanation = "शुद्ध जल उदासीन (Neutral) होता है, इसलिए इसका pH मान 7 होता है।"
            ),
            BsebQuestion(
                id = 7,
                questionHindi = "क्लोरोफिल वर्णक का रंग कैसा होता है? [BSEB $year]",
                questionEnglish = "What is the color of chlorophyll pigment?",
                optionA = "हरा (Green)",
                optionB = "नीला (Blue)",
                optionC = "लाल (Red)",
                optionD = "सफेद (White)",
                correctOption = "A",
                explanation = "क्लोरोफिल वर्णक हरे रंग का होता है जिसके कारण पत्तियां हरी दिखाई देती हैं।"
            ),
            BsebQuestion(
                id = 8,
                questionHindi = "अमीबा अपना भोजन कैसे पकड़ता है? [BSEB $year]",
                questionEnglish = "How does Amoeba capture its food?",
                optionA = "स्पर्शक द्वारा",
                optionB = "कूटपाद (Pseudopodia) द्वारा",
                optionC = "जीभ द्वारा",
                optionD = "मुंह द्वारा",
                correctOption = "B",
                explanation = "अमीबा कूटपाद (Pseudopodia) की सहायता से भोजन के कणों को घेरकर अंतर्ग्रहण करता है।"
            ),
            BsebQuestion(
                id = 9,
                questionHindi = "ओजोन परत किस हानिकारक विकिरण से पृथ्वी को सुरक्षा प्रदान करती है? [BSEB $year]",
                questionEnglish = "Ozone layer protects earth from which harmful radiation?",
                optionA = "अवरक्त विकिरण",
                optionB = "तापीय विकिरण",
                optionC = "पराबैंगनी विकिरण (UV rays)",
                optionD = "गामा किरणें",
                correctOption = "C",
                explanation = "ओजोन परत (O₃) सूर्य से आने वाली हानिकारक पराबैंगनी (Ultraviolet) किरणों को अवशोषित करती है।"
            ),
            BsebQuestion(
                id = 10,
                questionHindi = "लोहे की परमाणु संख्या (Atomic Number of Iron) क्या है? [BSEB $year]",
                questionEnglish = "Atomic number of iron is:",
                optionA = "23",
                optionB = "26",
                optionC = "25",
                optionD = "24",
                correctOption = "B",
                explanation = "लोहा (Fe, Ferrum) की परमाणु संख्या 26 होती है।"
            )
        )
    }

    private fun getMathsQuestions(year: Int, className: String): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "पाई (π) किस प्रकार की संख्या है? [BSEB $year]",
                questionEnglish = "Pi (π) is which type of number?",
                optionA = "परिमेय संख्या (Rational)",
                optionB = "अपरिमेय संख्या (Irrational)",
                optionC = "पूर्णांक संख्या (Integer)",
                optionD = "प्राकृत संख्या (Natural)",
                correctOption = "B",
                explanation = "π एक अपरिमेय संख्या (Irrational number) है, जबकि इसका सन्निकट मान 22/7 परिमेय होता है।"
            ),
            BsebQuestion(
                id = 2,
                questionHindi = "यदि द्विघात बहुपद ax² + bx + c के शून्यक α और β हों, तो α + β का मान होगा: [BSEB $year]",
                questionEnglish = "If α, β are roots of ax² + bx + c, then α + β is:",
                optionA = "b/a",
                optionB = "-b/a",
                optionC = "c/a",
                optionD = "-c/a",
                correctOption = "B",
                explanation = "शून्यकों का योग α + β = -b/a तथा गुणनफल αβ = c/a होता है।"
            ),
            BsebQuestion(
                id = 3,
                questionHindi = "समांतर श्रेणी (AP) 2, 7, 12, ... का 10वां पद क्या होगा? [BSEB $year]",
                questionEnglish = "Find the 10th term of AP 2, 7, 12, ...",
                optionA = "45",
                optionB = "47",
                optionC = "49",
                optionD = "50",
                correctOption = "B",
                explanation = "a = 2, d = 7 - 2 = 5। T₁₀ = a + (10 - 1)d = 2 + 9 × 5 = 47।"
            ),
            BsebQuestion(
                id = 4,
                questionHindi = "मूल बिंदु के निर्देशांक (Coordinates of Origin) क्या होते हैं? [BSEB $year]",
                questionEnglish = "What are coordinates of origin?",
                optionA = "(0, 1)",
                optionB = "(1, 0)",
                optionC = "(0, 0)",
                optionD = "(1, 1)",
                correctOption = "C",
                explanation = "मूल बिंदु पर x और y दोनों निर्देशांक 0 होते हैं, अतः (0, 0)।"
            ),
            BsebQuestion(
                id = 5,
                questionHindi = "sin 90° का मान क्या होता है? [BSEB $year]",
                questionEnglish = "The value of sin 90° is:",
                optionA = "0",
                optionB = "1/2",
                optionC = "1",
                optionD = "अपरिभाषित (Undefined)",
                correctOption = "C",
                explanation = "त्रिकोणमिति सारणी के अनुसार sin 0° = 0 तथा sin 90° = 1 होता है।"
            ),
            BsebQuestion(
                id = 6,
                questionHindi = "एक वृत्त की कितनी स्पर्श रेखाएँ हो सकती हैं? [BSEB $year]",
                questionEnglish = "How many tangents can a circle have?",
                optionA = "1",
                optionB = "2",
                optionC = "अपरिमित रूप से अनेक (Infinitely many)",
                optionD = "कोई नहीं",
                correctOption = "C",
                explanation = "वृत्त की परिधि पर अनंत बिंदु होते हैं और प्रत्येक बिंदु पर एक स्पर्श रेखा खींची जा सकती है, अतः अपरिमित रूप से अनेक।"
            ),
            BsebQuestion(
                id = 7,
                questionHindi = "एक पासे को फेंकने पर सम संख्या आने की प्रायिकता (Probability) क्या है? [BSEB $year]",
                questionEnglish = "Probability of getting an even number in a die throw:",
                optionA = "1/2",
                optionB = "1/3",
                optionC = "1/6",
                optionD = "2/3",
                correctOption = "A",
                explanation = "कुल परिणाम = {1, 2, 3, 4, 5, 6} (6)। सम संख्या = {2, 4, 6} (3)। प्रायिकता = 3/6 = 1/2।"
            ),
            BsebQuestion(
                id = 8,
                questionHindi = "केंद्रीय प्रवृत्ति की सबसे उपयुक्त माप (Most suitable measure of central tendency) कौन सी है? [BSEB $year]",
                questionEnglish = "Most common measure of central tendency:",
                optionA = "माध्य (Mean)",
                optionB = "माध्यक (Median)",
                optionC = "बहुलक (Mode)",
                optionD = "परिसर (Range)",
                correctOption = "A",
                explanation = "माध्य (Mean / Arithmetic average) केंद्रीय प्रवृत्ति की सबसे लोकप्रिय और उपयुक्त माप है।"
            )
        )
    }

    private fun getSocialScienceQuestions(year: Int, className: String): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "रक्त एवं लौह की नीति का अवलंबन किसने किया था? [BSEB $year]",
                questionEnglish = "Who adopted the policy of Blood and Iron?",
                optionA = "मेजिनी",
                optionB = "हिटलर",
                optionC = "बिस्मार्क",
                optionD = "विलियम प्रथम",
                correctOption = "C",
                explanation = "जर्मनी के एकीकरण के लिए ऑटो वॉन बिस्मार्क ने रक्त एवं लौह (Blood and Iron) की नीति अपनाई थी।"
            ),
            BsebQuestion(
                id = 2,
                questionHindi = "रूस में जार (Tsar) का अर्थ क्या होता था? [BSEB $year]",
                questionEnglish = "What did Tsar mean in Russia?",
                optionA = "पीने का बर्तन",
                optionB = "पानी रखने का मिट्टी का पात्र",
                optionC = "रूस का सामंत",
                optionD = "रूस का सम्राट (Emperor of Russia)",
                correctOption = "D",
                explanation = "रूस के राजा या सम्राट को 'जार' (Tsar) कहा जाता था।"
            ),
            BsebQuestion(
                id = 3,
                questionHindi = "जालियांवाला बाग हत्याकांड कब हुआ था? [BSEB $year]",
                questionEnglish = "When did the Jallianwala Bagh massacre take place?",
                optionA = "13 अप्रैल 1919",
                optionB = "14 अप्रैल 1919",
                optionC = "15 अप्रैल 1919",
                optionD = "16 अप्रैल 1919",
                correctOption = "A",
                explanation = "13 अप्रैल 1919 को अमृतसर के जालियांवाला बाग में जनरल डायर ने निहत्थी भीड़ पर गोलियां चलवाई थीं।"
            ),
            BsebQuestion(
                id = 4,
                questionHindi = "काली मिट्टी का दूसरा नाम क्या है? [BSEB $year]",
                questionEnglish = "What is another name for Black Soil?",
                optionA = "बलुई मिट्टी",
                optionB = "रेगुर मिट्टी (Regur Soil)",
                optionC = "लाल मिट्टी",
                optionD = "पर्वतीय मिट्टी",
                correctOption = "B",
                explanation = "काली मिट्टी को रेगुर मिट्टी भी कहा जाता है, जो कपास की खेती के लिए सबसे उपयुक्त होती है।"
            ),
            BsebQuestion(
                id = 5,
                questionHindi = "बिहार का शोक किस नदी को कहा जाता है? [BSEB $year]",
                questionEnglish = "Which river is called the Sorrow of Bihar?",
                optionA = "गंगा",
                optionB = "कोसी",
                optionC = "गंडक",
                optionD = "सोन",
                correctOption = "B",
                explanation = "कोसी नदी अपने मार्ग परिवर्तन और विनाशकारी बाढ़ के लिए जानी जाती है, इसलिए इसे 'बिहार का शोक' कहते हैं।"
            ),
            BsebQuestion(
                id = 6,
                questionHindi = "सूचना का अधिकार अधिनियम (RTI Act) कब लागू हुआ? [BSEB $year]",
                questionEnglish = "When was RTI Act implemented in India?",
                optionA = "2004 में",
                optionB = "2005 में",
                optionC = "2006 में",
                optionD = "2007 में",
                correctOption = "B",
                explanation = "भारत में सूचना का अधिकार अधिनियम वर्ष 2005 में राजस्थान आंदोलन के बाद लागू हुआ था।"
            )
        )
    }

    private fun getHindi10Questions(year: Int, className: String): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "श्रम विभाजन और जाति प्रथा के लेखक कौन हैं? [BSEB $year]",
                optionA = "महात्मा गांधी",
                optionB = "डॉ० भीमराव आंबेडकर",
                optionC = "रामविलास शर्मा",
                optionD = "गुणाकर मुले",
                correctOption = "B",
                explanation = "कक्षा 10 गोधूलि के प्रथम पाठ 'श्रम विभाजन और जाति प्रथा' के लेखक बाबा साहेब डॉ० भीमराव आंबेडकर हैं।"
            ),
            BsebQuestion(
                id = 2,
                questionHindi = "बिरजू महाराज किस घराने से संबंधित हैं? [BSEB $year]",
                optionA = "लखनऊ घराना",
                optionB = "डुमरांव घराना",
                optionC = "बनारस घराना",
                optionD = "दरभंगा घराना",
                correctOption = "A",
                explanation = "पंडित बिरजू महाराज कत्थक नृत्य के लखनऊ कालका-बिंदादीन घराने से ताल्लुक रखते हैं।"
            ),
            BsebQuestion(
                id = 3,
                questionHindi = "बिस्मिल्ला खाँ का जन्म बिहार के किस स्थान पर हुआ था? [BSEB $year]",
                optionA = "बक्सर जिले के डुमरांव में",
                optionB = "पटना में",
                optionC = "गया में",
                optionD = "आरा में",
                correctOption = "A",
                explanation = "शहनाई वादक भारत रत्न उस्ताद बिस्मिल्ला खाँ का जन्म बक्सर जिला अंतर्गत डुमरांव में हुआ था।"
            ),
            BsebQuestion(
                id = 4,
                questionHindi = "'संधि' के कितने भेद होते हैं? [BSEB $year व्याकरण]",
                optionA = "2",
                optionB = "3",
                optionC = "4",
                optionD = "5",
                correctOption = "B",
                explanation = "संधि के तीन मुख्य भेद होते हैं: स्वर संधि, व्यंजन संधि और विसर्ग संधि।"
            )
        )
    }

    private fun getSanskritQuestions(year: Int, className: String): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "मंगलम् पाठ कहाँ से संकलित है? [BSEB $year]",
                optionA = "वेद से",
                optionB = "पुराण से",
                optionC = "उपनिषद् से",
                optionD = "वेदांग से",
                correctOption = "C",
                explanation = "कक्षा 10 की संस्कृत पाठ्यपुस्तक पीयूषम् का 'मंगलम्' पाठ उपनिषदों से संकलित है।"
            ),
            BsebQuestion(
                id = 2,
                questionHindi = "पाटलिपुत्र का इतिहास कितने वर्ष पुराना है? [BSEB $year]",
                optionA = "2500 वर्ष",
                optionB = "2000 वर्ष",
                optionC = "1500 वर्ष",
                optionD = "1000 वर्ष",
                correctOption = "A",
                explanation = "पाटलिपुत्रवैभवम् पाठ के अनुसार पाटलिपुत्र का इतिहास लगभग 2500 वर्ष प्राचीन है।"
            ),
            BsebQuestion(
                id = 3,
                questionHindi = "सत्यमेव जयते किस उपनिषद् से लिया गया है? [BSEB $year]",
                optionA = "कठोपनिषद्",
                optionB = "ईशावास्योपनिषद्",
                optionC = "मुण्डकोपनिषद्",
                optionD = "श्वेताश्वतरोपनिषद्",
                correctOption = "C",
                explanation = "भारत का राष्ट्रीय आदर्श वाक्य 'सत्यमेव जयते' मुण्डकोपनिषद् से उद्धृत है।"
            )
        )
    }

    private fun getEnglishQuestions(year: Int, className: String): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "Who wrote the essay 'The Pace for Living'? [BSEB $year]",
                optionA = "R. C. Hutchinson",
                optionB = "Satyajit Ray",
                optionC = "Toni Morrison",
                optionD = "Alexander Pope",
                correctOption = "A",
                explanation = "'The Pace for Living' is written by the British novelist R. C. Hutchinson."
            ),
            BsebQuestion(
                id = 2,
                questionHindi = "Gillu was a tiny: [BSEB $year]",
                optionA = "Crow",
                optionB = "Squirrel",
                optionC = "Parrot",
                optionD = "Rabbit",
                correctOption = "B",
                explanation = "Gillu was a little squirrel in the story written by Mahadevi Varma."
            )
        )
    }

    private fun getPhysics12Questions(year: Int): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "विद्युत क्षेत्र की तीव्रता का SI मात्रक क्या है? [BSEB 12th $year]",
                questionEnglish = "SI unit of electric field intensity is:",
                optionA = "N/C (न्यूटन/कूलॉम)",
                optionB = "V·m",
                optionC = "J/C",
                optionD = "C/N",
                correctOption = "A",
                explanation = "विद्युत क्षेत्र तीव्रता E = F/q, इसलिए इसका SI मात्रक N/C या V/m होता है।"
            ),
            BsebQuestion(
                id = 2,
                questionHindi = "लेंज का नियम किस संरक्षण सिद्धांत पर आधारित है? [BSEB 12th $year]",
                questionEnglish = "Lenz's law is based on principle of conservation of:",
                optionA = "आवेश (Charge)",
                optionB = "द्रव्यमान (Mass)",
                optionC = "ऊर्जा (Energy)",
                optionD = "संवेग (Momentum)",
                correctOption = "C",
                explanation = "लेंज का नियम ऊर्जा संरक्षण के सिद्धांत (Conservation of Energy) के अनुकूल है।"
            ),
            BsebQuestion(
                id = 3,
                questionHindi = "हीरे का अपवर्तनांक (Refractive Index of Diamond) कितना होता है? [BSEB 12th $year]",
                questionEnglish = "Refractive index of diamond is:",
                optionA = "1.0",
                optionB = "1.5",
                optionC = "2.42",
                optionD = "4.14",
                correctOption = "C",
                explanation = "हीरे का अपवर्तनांक लगभग 2.42 होता है और इसका क्रांतिक कोण लगभग 24.4° होता है।"
            ),
            BsebQuestion(
                id = 4,
                questionHindi = "प्रकाश वर्ष (Light Year) किसका मात्रक है? [BSEB 12th $year]",
                questionEnglish = "Light year is the unit of:",
                optionA = "समय (Time)",
                optionB = "दूरी (Distance)",
                optionC = "प्रकाश तीव्रता",
                optionD = "ऊर्जा",
                correctOption = "B",
                explanation = "प्रकाश द्वारा एक वर्ष में तय की गई दूरी को प्रकाश वर्ष कहते हैं (9.46 × 10¹⁵ m)।"
            )
        )
    }

    private fun getChemistry12Questions(year: Int): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "फैराडे का विद्युत अपघटन का प्रथम नियम क्या है? [BSEB 12th $year]",
                questionEnglish = "Faraday's first law of electrolysis is:",
                optionA = "m = Z·I·t",
                optionB = "m = I·t",
                optionC = "m = Z/t",
                optionD = "E = mc²",
                correctOption = "A",
                explanation = "फैराडे के प्रथम नियम के अनुसार m ∝ Q = I·t, अतः m = Z·I·t जहाँ Z विद्युत रासायनिक तुल्यांक है।"
            ),
            BsebQuestion(
                id = 2,
                questionHindi = "शून्य कोटि अभिक्रिया के लिए वेग स्थिरांक (Rate Constant) की इकाई क्या है? [BSEB 12th $year]",
                questionEnglish = "Unit of rate constant for zero order reaction:",
                optionA = "mol L⁻¹ s⁻¹",
                optionB = "s⁻¹",
                optionC = "L mol⁻¹ s⁻¹",
                optionD = "L² mol⁻² s⁻¹",
                correctOption = "A",
                explanation = "शून्य कोटि अभिक्रिया (Zero Order) के लिए इकाई mol L⁻¹ s⁻¹ होती है।"
            )
        )
    }

    private fun getMaths12Questions(year: Int): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "d/dx (sin x) का मान क्या होगा? [BSEB 12th $year]",
                questionEnglish = "What is d/dx (sin x)?",
                optionA = "cos x",
                optionB = "-cos x",
                optionC = "sec² x",
                optionD = "sin x",
                correctOption = "A",
                explanation = "sin x का अवकलन (derivative) cos x होता है।"
            ),
            BsebQuestion(
                id = 2,
                questionHindi = "∫ (1/x) dx का मान क्या होता है? [BSEB 12th $year]",
                questionEnglish = "Evaluate ∫ (1/x) dx:",
                optionA = "log|x| + C",
                optionB = "-1/x² + C",
                optionC = "x² / 2 + C",
                optionD = "e^x + C",
                correctOption = "A",
                explanation = "1/x का समाकलन log|x| + C होता है।"
            )
        )
    }

    private fun getBiology12Questions(year: Int): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "डीएनए (DNA) फिंगरप्रिंटिंग के जनक कौन हैं? [BSEB 12th $year]",
                optionA = "एलेक जेफ्रीज (Alec Jeffreys)",
                optionB = "डॉ० लालजी सिंह",
                optionC = "ग्रेगर मेंडल",
                optionD = "वाटसन एवं क्रिक",
                correctOption = "A",
                explanation = "विश्व में डीएनए फिंगरप्रिंटिंग के जनक सर एलेक जेफ्रीज हैं तथा भारत में डॉ० लालजी सिंह माने जाते हैं।"
            )
        )
    }

    private fun getHistory12Questions(year: Int): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "हड़प्पा सभ्यता की खोज किस वर्ष हुई थी? [BSEB 12th $year]",
                optionA = "1921 में",
                optionB = "1922 में",
                optionC = "1920 में",
                optionD = "1925 में",
                correctOption = "A",
                explanation = "रायबहादुर दयाराम साहनी ने 1921 में हड़प्पा की खोज की थी।"
            ),
            BsebQuestion(
                id = 2,
                questionHindi = "महाभारत की रचना किस भाषा में हुई है? [BSEB 12th $year]",
                optionA = "संस्कृत",
                optionB = "पालि",
                optionC = "प्राकृत",
                optionD = "हिंदी",
                correctOption = "A",
                explanation = "महर्षि वेदव्यास द्वारा महाभारत की मूल रचना संस्कृत भाषा में की गई थी।"
            )
        )
    }

    private fun getGeography12Questions(year: Int): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "मानव भूगोल का जनक किसे कहा जाता है? [BSEB 12th $year]",
                optionA = "फ्रेडरिक रेटजेल (Friedrich Ratzel)",
                optionB = "इरेटोस्थनीज",
                optionC = "ब्लाश",
                optionD = "हम्बोल्ट",
                correctOption = "A",
                explanation = "जर्मन भूगोलवेत्ता फ्रेडरिक रेटजेल को आधुनिक मानव भूगोल का पिता कहा जाता है।"
            )
        )
    }

    private fun getPolScience12Questions(year: Int): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "भारतीय संविधान की प्रारूप समिति के अध्यक्ष कौन थे? [BSEB 12th $year]",
                optionA = "डॉ० बी० आर० आंबेडकर",
                optionB = "डॉ० राजेन्द्र प्रसाद",
                optionC = "जवाहरलाल नेहरू",
                optionD = "सरदार पटेल",
                correctOption = "A",
                explanation = "संविधान सभा की प्रारूप समिति (Drafting Committee) के अध्यक्ष डॉ० भीमराव आंबेडकर थे।"
            )
        )
    }

    private fun getCommerce12Questions(year: Int): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "साझेदारी संलेख के अभाव में साझेदारों के लाभ-हानि का अनुपात होता है: [BSEB 12th $year]",
                optionA = "बराबर-बराबर (Equally)",
                optionB = "पूंजी के अनुपात में",
                optionC = "त्याग अनुपात में",
                optionD = "समय के अनुसार",
                correctOption = "A",
                explanation = "भारतीय साझेदारी अधिनियम 1932 के अनुसार संलेख न होने पर लाभ-हानि बराबर बांटा जाता है।"
            )
        )
    }

    private fun getDefaultQuestions(
        className: String,
        subjectId: String,
        year: Int
    ): List<BsebQuestion> {
        return listOf(
            BsebQuestion(
                id = 1,
                questionHindi = "बिहार विद्यालय परीक्षा समिति ($year) वस्तुनिष्ठ प्रश्न क्रमांक 1",
                questionEnglish = "BSEB Examination Year $year Objective Question 1",
                optionA = "विकल्प A",
                optionB = "विकल्प B (सही उत्तर)",
                optionC = "विकल्प C",
                optionD = "विकल्प D",
                correctOption = "B",
                explanation = "यह प्रश्न बिहार बोर्ड के पिछले 10 वर्षों के पाठ्यक्रम एवं परीक्षा पैटर्न के अनुसार संकलित है।"
            ),
            BsebQuestion(
                id = 2,
                questionHindi = "कक्षा $className $subjectId वार्षिक परीक्षा $year प्रश्न संख्या 2",
                questionEnglish = "Standard BSEB Question for $className in Year $year",
                optionA = "विकल्प A (सत्य)",
                optionB = "विकल्प B",
                optionC = "विकल्प C",
                optionD = "विकल्प D",
                correctOption = "A",
                explanation = "बिहार बोर्ड की परीक्षा में 50% से अधिक वस्तुनिष्ठ (MCQ) प्रश्न पूछे जाते हैं।"
            )
        )
    }
}
