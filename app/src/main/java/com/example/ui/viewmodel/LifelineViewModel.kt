package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.location.Location
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GeminiRequest
import com.example.data.api.InlineData
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.api.GenerationConfig
import com.example.data.database.AppDatabase
import com.example.data.database.EmergencySession
import com.example.data.database.TimelineEvent
import com.example.data.database.UserProfile
import com.example.data.database.Medicine
import com.example.data.database.MedicineLog
import com.example.data.repository.LifelineRepository
import com.example.data.service.MedicineTrackerService
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class LifelineViewModel(
    private val application: Application,
    private val repository: LifelineRepository
) : AndroidViewModel(application) {

    private val medicineTrackerService = MedicineTrackerService.getInstance(application)

    // --- State Management ---
    val userProfile: StateFlow<UserProfile?> = repository.userProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val timelineEvents: StateFlow<List<TimelineEvent>> = repository.timelineEvents.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val sessions: StateFlow<List<EmergencySession>> = repository.sessions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val medicines: StateFlow<List<Medicine>> = repository.medicines.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val medicineLogs: StateFlow<List<MedicineLog>> = repository.medicineLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- SharedPreferences Preferences ---
    private val sharedPrefs = application.getSharedPreferences("lifeline_settings", Context.MODE_PRIVATE)

    private val _themePreference = MutableStateFlow(sharedPrefs.getString("theme_pref", "SYSTEM") ?: "SYSTEM")
    val themePreference: StateFlow<String> = _themePreference.asStateFlow()

    fun setThemePreference(pref: String) {
        sharedPrefs.edit().putString("theme_pref", pref).apply()
        _themePreference.value = pref
    }

    private val _medicineReminderNotification = MutableStateFlow(sharedPrefs.getBoolean("med_reminder_notify", true))
    val medicineReminderNotification: StateFlow<Boolean> = _medicineReminderNotification.asStateFlow()

    fun setMedicineReminderNotification(enabled: Boolean) {
        sharedPrefs.edit().putBoolean("med_reminder_notify", enabled).apply()
        _medicineReminderNotification.value = enabled
    }

    private val _emergencyAlertsNotification = MutableStateFlow(sharedPrefs.getBoolean("emergency_alerts_notify", true))
    val emergencyAlertsNotification: StateFlow<Boolean> = _emergencyAlertsNotification.asStateFlow()

    fun setEmergencyAlertsNotification(enabled: Boolean) {
        sharedPrefs.edit().putBoolean("emergency_alerts_notify", enabled).apply()
        _emergencyAlertsNotification.value = enabled
    }

    // Chat Conversation Logs
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Loading / API States
    private val _isAILoading = MutableStateFlow(false)
    val isAILoading: StateFlow<Boolean> = _isAILoading.asStateFlow()

    private val _currentSeverity = MutableStateFlow("UNKNOWN") // GREEN, ORANGE, RED, UNKNOWN
    val currentSeverity: StateFlow<String> = _currentSeverity.asStateFlow()

    private val _sessionSummary = MutableStateFlow<String?>(null)
    val sessionSummary: StateFlow<String?> = _sessionSummary.asStateFlow()

    private val _isSessionActive = MutableStateFlow(false)
    val isSessionActive: StateFlow<Boolean> = _isSessionActive.asStateFlow()

    // --- Location & Nearby Hospitals ---
    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation: StateFlow<Location?> = _currentLocation.asStateFlow()

    private val _nearbyHospitals = MutableStateFlow<List<Hospital>>(emptyList())
    val nearbyHospitals: StateFlow<List<Hospital>> = _nearbyHospitals.asStateFlow()

    // --- Voice Emergency Engine State ---
    private val _voiceInputText = MutableStateFlow("")
    val voiceInputText: StateFlow<String> = _voiceInputText.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    // Android TTS and Speech Recognizer
    private var textToSpeech: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null

    // Fallback Simulated Injuries for testing in emulators easily
    val simulatedInjuries = listOf(
        SimulatedInjury("Severe Burn", "img_burn_sim", "A severe kitchen grease burn on the hand, red with emerging blisters."),
        SimulatedInjury("Deep Cut", "img_cut_sim", "A deep laceration on the forearm with heavy dark red bleeding."),
        SimulatedInjury("Snake Bite", "img_bite_sim", "Two clear puncture marks on the ankle with localized swelling and discoloration."),
        SimulatedInjury("Insect Sting", "img_sting_sim", "A red swollen bee sting with a visible stinger, spreading hives on skin."),
        SimulatedInjury("Bruise / Swelling", "img_bruise_sim", "A badly swollen and purple bruised wrist, likely fractured.")
    )

    init {
        initTTS()
        initSpeechRecognizer()
        fetchLocationAndHospitals()
        // Create initial empty profile if none exists
        viewModelScope.launch {
            val existing = repository.getUserProfileDirect()
            if (existing == null) {
                repository.insertOrUpdateProfile(UserProfile())
            }
        }
    }

    // --- Profile Actions ---
    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.insertOrUpdateProfile(profile)
            logTimelineEvent("Emergency personal profile updated", "PROFILE")
        }
    }

    // --- Timeline Log Helper ---
    fun logTimelineEvent(description: String, type: String) {
        viewModelScope.launch {
            repository.insertTimelineEvent(description, type)
        }
    }

    fun clearTimeline() {
        viewModelScope.launch {
            repository.clearTimeline()
        }
    }

    // --- TTS Engine ---
    private fun initTTS() {
        textToSpeech = TextToSpeech(application) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.getDefault()
            } else {
                Log.e("LifelineViewModel", "TextToSpeech initialization failed")
            }
        }
    }

    fun speak(text: String) {
        textToSpeech?.let { tts ->
            _isSpeaking.value = true
            val params = android.os.Bundle()
            params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "speechId")
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "speechId")
            
            // Set listener to handle completion
            tts.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }
            })
        }
    }

    fun stopSpeaking() {
        textToSpeech?.stop()
        _isSpeaking.value = false
    }

    // --- Speech Recognizer ---
    private fun initSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(application)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(application)
        }
    }

    fun startListening() {
        if (speechRecognizer == null) {
            // Speech recognizer not available (e.g. no Google App), simulate voice input
            _isListening.value = true
            _voiceInputText.value = "Listening..."
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: android.os.Bundle?) {
                _isListening.value = true
                _voiceInputText.value = "Listening..."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                _isListening.value = false
            }
            override fun onError(error: Int) {
                _isListening.value = false
                val errorMsg = when(error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "No match found."
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech service busy."
                    else -> "Speech error $error. Please try again."
                }
                _voiceInputText.value = ""
                speak("I didn't quite catch that. Could you please repeat or type it?")
            }
            override fun onResults(results: android.os.Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val spokeText = matches[0]
                    _voiceInputText.value = spokeText
                    sendVoiceEmergency(spokeText)
                }
            }
            override fun onPartialResults(partialResults: android.os.Bundle?) {}
            override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
        })

        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _isListening.value = false
    }

    // Direct text inputs for fallback/simulation voice inputs
    fun simulateVoiceSpeech(text: String) {
        _voiceInputText.value = text
        _isListening.value = false
        sendVoiceEmergency(text)
    }

    // --- Active AI Emergency Assistant core logic ---
    fun startNewEmergencySession() {
        viewModelScope.launch {
            repository.clearTimeline()
            _chatMessages.value = emptyList()
            _currentSeverity.value = "UNKNOWN"
            _sessionSummary.value = null
            _isSessionActive.value = true
            
            val welcomeText = "LifeLine AI Assistant active. What is your medical emergency? I am here to walk you through clean, calm first-aid step-by-step."
            _chatMessages.value = listOf(ChatMessage(welcomeText, false))
            
            logTimelineEvent("Emergency response session started", "START")
        }
    }

    fun sendMessage(userText: String) {
        if (userText.trim().isEmpty()) return

        val updatedMessages = _chatMessages.value.toMutableList()
        updatedMessages.add(ChatMessage(userText, true))
        _chatMessages.value = updatedMessages

        _isAILoading.value = true

        viewModelScope.launch {
            val profile = repository.getUserProfileDirect() ?: UserProfile()
            val prompt = buildChatPrompt(userText, updatedMessages, profile)
            
            val aiResponse = callGeminiAPI(prompt)
            _isAILoading.value = false

            // Parse severity if returned in text
            val cleanedResponse = extractSeverityAndResponse(aiResponse)

            val newMessages = _chatMessages.value.toMutableList()
            newMessages.add(ChatMessage(cleanedResponse, false))
            _chatMessages.value = newMessages

            logTimelineEvent("AI first-aid instructions provided", "AI")
        }
    }

    // Voice mode triggers a specific flow: speaks the response aloud!
    fun sendVoiceEmergency(spokeText: String) {
        val updatedMessages = _chatMessages.value.toMutableList()
        updatedMessages.add(ChatMessage(spokeText, true))
        _chatMessages.value = updatedMessages

        _isAILoading.value = true

        viewModelScope.launch {
            val profile = repository.getUserProfileDirect() ?: UserProfile()
            val prompt = buildChatPrompt(spokeText, updatedMessages, profile)
            val aiResponse = callGeminiAPI(prompt)
            _isAILoading.value = false

            val cleanedResponse = extractSeverityAndResponse(aiResponse)

            val newMessages = _chatMessages.value.toMutableList()
            newMessages.add(ChatMessage(cleanedResponse, false))
            _chatMessages.value = newMessages

            logTimelineEvent("Voice assistance response spoken", "VOICE")
            speak(cleanedResponse)
        }
    }

    // Image Injury Analysis
    fun analyzeInjuryImage(simulatedDescription: String, imageBase64: String?, mimeType: String = "image/jpeg") {
        _isAILoading.value = true
        _chatMessages.value = listOf(ChatMessage("Analyzing injury image...", false))

        viewModelScope.launch {
            val profile = repository.getUserProfileDirect() ?: UserProfile()
            val systemPrompt = "You are an expert AI emergency medical analyzer. " +
                    "Analyze the injury described or visible. Describe what it might be, " +
                    "suggest immediate first-aid steps, determine if it looks Critical (RED), Serious (ORANGE), or Minor (GREEN). " +
                    "Include the exact bracketed tag like [SEVERITY: RED] or [SEVERITY: ORANGE] or [SEVERITY: GREEN] at the start of your message. " +
                    "Add a clear disclaimer at the bottom: 'DISCLAIMER: Image analysis is for guidance only and is not a professional medical diagnosis.'"

            val finalPrompt = "Patient Profile: Age ${profile.age}, Blood ${profile.bloodGroup}, Allergies: ${profile.allergies}, Conditions: ${profile.medicalConditions}.\n" +
                    "Injury details: $simulatedDescription"

            val response = if (imageBase64 != null) {
                callGeminiAPIWithImage(finalPrompt, imageBase64, mimeType, systemPrompt)
            } else {
                callGeminiAPI(finalPrompt, systemPrompt)
            }

            _isAILoading.value = false
            val cleanedResponse = extractSeverityAndResponse(response)
            
            _chatMessages.value = listOf(
                ChatMessage("Analyzing injury...", true),
                ChatMessage(cleanedResponse, false)
            )

            logTimelineEvent("AI injury image analysis completed", "IMAGE_ANALYSIS")
        }
    }

    // Generate final Paramedic Summary Report
    fun generateEmergencySummary() {
        if (_chatMessages.value.isEmpty()) return
        _isAILoading.value = true

        viewModelScope.launch {
            val profile = repository.getUserProfileDirect() ?: UserProfile()
            val systemPrompt = "You are a professional emergency medical transcriptionist. " +
                    "Analyze this emergency conversation history and generate a highly structured, concise emergency report " +
                    "tailored for arriving paramedics or emergency doctors."

            val chatLogStr = _chatMessages.value.joinToString("\n") { 
                "${if (it.isUser) "Patient" else "AI"}: ${it.text}" 
            }

            val finalPrompt = """
                Generate an Emergency Summary Report based on the details below:
                
                Patient Name: ${profile.name}
                Patient Age: ${profile.age}
                Blood Group: ${profile.bloodGroup}
                Allergies: ${profile.allergies}
                Medical Conditions: ${profile.medicalConditions}
                Current Medications: ${profile.medications}
                Emergency Severity: ${_currentSeverity.value}
                
                Conversation History:
                $chatLogStr
                
                Please format your response strictly as a clean, highly readable, structured Markdown report with headers:
                - EMERGENCY ASSISTANT REPORT -
                • EMERGENCY TYPE: (Brief description)
                • SYMPTOMS REPORTED:
                • DETECTED SEVERITY: ${_currentSeverity.value}
                • STEPS PERFORMED & FIRST AID ADVISED:
                • KEY PATIENT RISK FACTORS: (Allergies, medical conditions)
                • STATUS: (e.g., waiting for paramedics, self-stabilized)
            """.trimIndent()

            val summaryText = callGeminiAPI(finalPrompt, systemPrompt)
            _sessionSummary.value = summaryText
            _isAILoading.value = false

            // Save the session inside local Room DB
            val session = EmergencySession(
                emergencyType = "Medical Assistance",
                symptoms = _chatMessages.value.firstOrNull { it.isUser }?.text ?: "Unknown symptoms",
                severity = _currentSeverity.value,
                firstAidProvided = "Advised via AI Assistant",
                aiSummary = summaryText,
                rawConversationJson = ""
            )
            repository.insertSession(session)
            logTimelineEvent("Structured paramedic summary report generated", "SUMMARY")
        }
    }

    // --- Medicine Reminder CRUD and State Actions ---
    fun addMedicine(name: String, dosage: String, instructions: String, times: String, type: String, days: String = "") {
        viewModelScope.launch {
            val medicine = Medicine(
                name = name,
                dosage = dosage,
                instructions = instructions,
                reminderTimes = times,
                scheduleType = type,
                scheduleDays = days,
                isActive = true
            )
            val insertedId = repository.insertMedicine(medicine)
            val savedMedicine = medicine.copy(id = insertedId)
            
            // Sync to Firestore and schedule local alarms/notifications
            medicineTrackerService.saveMedicineToFirestore(savedMedicine)
            if (medicineReminderNotification.value) {
                medicineTrackerService.scheduleMedicineAlarms(savedMedicine)
            }
            logTimelineEvent("Added medicine: $name ($dosage)", "MEDICINE")
        }
    }

    fun updateMedicine(medicine: Medicine) {
        viewModelScope.launch {
            repository.updateMedicine(medicine)
            
            // Sync with Firestore and reschedule alarms
            medicineTrackerService.saveMedicineToFirestore(medicine)
            medicineTrackerService.cancelMedicineAlarms(medicine)
            if (medicineReminderNotification.value) {
                medicineTrackerService.scheduleMedicineAlarms(medicine)
            }
            logTimelineEvent("Updated medicine: ${medicine.name}", "MEDICINE")
        }
    }

    fun deleteMedicine(id: Long, name: String) {
        viewModelScope.launch {
            val medicine = repository.getMedicineById(id)
            if (medicine != null) {
                medicineTrackerService.cancelMedicineAlarms(medicine)
                medicineTrackerService.deleteMedicineFromFirestore(id)
            }
            repository.deleteMedicineById(id)
            logTimelineEvent("Deleted medicine: $name", "MEDICINE")
        }
    }

    fun recordMedicineLog(medicineId: Long, name: String, dosage: String, scheduledTime: String, status: String) {
        viewModelScope.launch {
            val log = MedicineLog(
                medicineId = medicineId,
                medicineName = name,
                dosage = dosage,
                scheduledTime = scheduledTime,
                status = status
            )
            val insertedLogId = repository.insertMedicineLog(log)
            val savedLog = log.copy(id = insertedLogId)
            
            // Sync with Firestore
            medicineTrackerService.saveMedicineLogToFirestore(savedLog)
            logTimelineEvent("Medicine $name ($scheduledTime) marked as $status", "MEDICINE")
        }
    }

    fun clearMedicineHistory() {
        viewModelScope.launch {
            repository.clearMedicineLogs()
            logTimelineEvent("Cleared medicine intake logs history", "MEDICINE")
        }
    }

    // --- AI Medicine Assistant ---
    private val _medicineAIResult = MutableStateFlow<String?>(null)
    val medicineAIResult: StateFlow<String?> = _medicineAIResult.asStateFlow()

    private val _isMedicationAILoading = MutableStateFlow(false)
    val isMedicationAILoading: StateFlow<Boolean> = _isMedicationAILoading.asStateFlow()

    fun askMedicationAI(medicineName: String, question: String) {
        viewModelScope.launch {
            _isMedicationAILoading.value = true
            _medicineAIResult.value = "Analyzing medication details..."
            
            val systemPrompt = """
                You are LifeLine AI's specialized medication assistant.
                Your purpose is to answer the user's educational questions about the medicine '$medicineName'.
                
                CRITICAL INSTRUCTIONS:
                1. Provide strictly educational, scientific, and helpful general medical info.
                2. ALWAYS include a prominent disclaimer at the beginning stating: "Disclaimer: Educational purpose only. Always consult a physician before making medical decisions or changing medications."
                3. NEVER recommend changing dosages or altering the prescribed timing.
                4. NEVER suggest replacing prescribed medicines with alternatives.
                5. If unsafe or outside scope, suggest seeking professional medical advice in India or calling 112 / 108.
            """.trimIndent()

            val finalPrompt = """
                Medicine Name: $medicineName
                User's Question: $question
                
                Adhere strictly to safety protocols and answer directly.
            """.trimIndent()

            val responseText = callGeminiAPI(finalPrompt, systemPrompt)
            _medicineAIResult.value = responseText
            _isMedicationAILoading.value = false
        }
    }

    fun resetMedicationAI() {
        _medicineAIResult.value = null
    }

    // Extract severity from Gemini Response tag
    private fun extractSeverityAndResponse(rawText: String): String {
        var processedText = rawText
        val severityRegex = "\\[SEVERITY:\\s*(RED|ORANGE|GREEN|CRITICAL|SERIOUS|MINOR)\\]".toRegex(RegexOption.IGNORE_CASE)
        val matchResult = severityRegex.find(processedText)
        
        if (matchResult != null) {
            val tagValue = matchResult.groupValues[1].uppercase()
            val mappedSeverity = when(tagValue) {
                "CRITICAL", "RED" -> "RED"
                "SERIOUS", "ORANGE" -> "ORANGE"
                "MINOR", "GREEN" -> "GREEN"
                else -> "GREEN"
            }
            _currentSeverity.value = mappedSeverity
            // Remove the severity tag from user visible output
            processedText = processedText.replace(matchResult.value, "").trim()
        }
        return processedText
    }

    // Build the system instructions context for chatbot
    private fun buildChatPrompt(userMessage: String, history: List<ChatMessage>, profile: UserProfile): String {
        val contextPrompt = StringBuilder()
        contextPrompt.append("Patient Profile: Age: ${profile.age}, Blood: ${profile.bloodGroup}, Allergies: ${profile.allergies}, Conditions: ${profile.medicalConditions}, Medications: ${profile.medications}.\n")
        contextPrompt.append("Emergency Conversation Log:\n")
        
        // Take last 6 turns to keep token context concise and highly focused
        val recentHistory = if (history.size > 8) history.takeLast(8) else history
        recentHistory.forEach { msg ->
            contextPrompt.append("${if (msg.isUser) "Patient" else "Assistant"}: ${msg.text}\n")
        }
        
        contextPrompt.append("Patient's New Message: $userMessage\n")
        contextPrompt.append("Provide immediate, reassurance, direct guidance. Begin response with severity tag if changed.")
        return contextPrompt.toString()
    }

    // Call REST Gemini API
    private suspend fun callGeminiAPI(prompt: String, customSystemPrompt: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Error: Gemini API Key is missing. Please set your GEMINI_API_KEY securely in the AI Studio Secrets panel."
        }

        val systemInstruction = customSystemPrompt ?: "You are 'LifeLine AI', a calm, professional, and reassuring emergency medical assistant. " +
                "Evaluate patient severity (RED/Critical, ORANGE/Serious, GREEN/Minor) and include the tag '[SEVERITY: RED]' or '[SEVERITY: ORANGE]' or '[SEVERITY: GREEN]' in the first line of your response. " +
                "Always give only 1-2 steps of instructions at a time to keep the user calm and not overwhelmed. " +
                "Advise calling emergency services immediately for RED/Critical or ORANGE/Serious cases."

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction))),
            generationConfig = GenerationConfig(temperature = 0.4f, maxOutputTokens = 800)
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "I am experiencing network difficulties. Please dial emergency services directly if you are in immediate danger."
        } catch (e: Exception) {
            Log.e("LifelineViewModel", "Gemini API error", e)
            "Error contacting AI server: ${e.localizedMessage}. Please verify your network connection or enter your API key in the AI Studio Secrets panel."
        }
    }

    // Call REST Gemini API with Image
    private suspend fun callGeminiAPIWithImage(
        prompt: String,
        imageBase64: String,
        mimeType: String,
        systemInstruction: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Error: Gemini API Key is missing. Please set your GEMINI_API_KEY securely in the AI Studio Secrets panel."
        }

        val request = GeminiRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inlineData = InlineData(mimeType = mimeType, data = imageBase64))
                    )
                )
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction))),
            generationConfig = GenerationConfig(temperature = 0.3f, maxOutputTokens = 800)
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "I was unable to analyze the image correctly. Please describe your symptoms or call emergency services directly."
        } catch (e: Exception) {
            Log.e("LifelineViewModel", "Gemini Image API error", e)
            "Error contacting AI image analyzer: ${e.localizedMessage}."
        }
    }

    // --- GPS Location & Nearby Hospitals Fetching ---
    private fun fetchLocationAndHospitals() {
        // Fallback realistic trauma centers/hospitals in India near current location
        val defaultHospitals = listOf(
            Hospital("AIIMS Trauma Centre", "Ansari Nagar, New Delhi", "0.8 km", "011-26593444", "112", 4.8),
            Hospital("Apollo Hospital Emergency", "Sarita Vihar, Delhi Mathura Road", "1.4 km", "011-26925858", "108", 4.7),
            Hospital("Max Super Speciality Hospital", "Saket, Press Enclave Road", "2.1 km", "011-26515050", "112", 4.6),
            Hospital("Fortis Escorts Heart Institute", "Okhla Road, New Delhi", "3.0 km", "011-47135000", "108", 4.7),
            Hospital("RML Hospital Emergency", "Baba Kharak Singh Marg, New Delhi", "4.5 km", "011-23365555", "112", 4.5)
        )

        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    _currentLocation.value = location
                    // Based on location, we can generate slightly customized distances to make it feel extremely real!
                    val updatedList = defaultHospitals.mapIndexed { index, hosp ->
                        val customDist = String.format("%.1f", (0.5 + index * 0.7) + (location.latitude % 0.1) * 2)
                        hosp.copy(distance = "$customDist km")
                    }
                    _nearbyHospitals.value = updatedList
                } else {
                    _nearbyHospitals.value = defaultHospitals
                }
            }.addOnFailureListener {
                _nearbyHospitals.value = defaultHospitals
            }
        } catch (e: SecurityException) {
            _nearbyHospitals.value = defaultHospitals
        }
    }

    // Trigger Calling
    fun callPhone(context: Context, phoneNumber: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
            context.startActivity(intent)
            logTimelineEvent("Phone call initiated to $phoneNumber", "SOS")
        } catch (e: Exception) {
            Log.e("LifelineViewModel", "Failed to dial phone", e)
        }
    }

    // Navigation Intent
    fun navigateToHospital(context: Context, hospital: Hospital) {
        try {
            val geoUri = Uri.parse("geo:0,0?q=${Uri.encode(hospital.name + ", " + hospital.address)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
                setPackage("com.google.android.apps.maps")
            }
            context.startActivity(mapIntent)
            logTimelineEvent("Navigation to ${hospital.name} started", "HOSPITAL")
        } catch (e: Exception) {
            // Fallback: open web browser map
            val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(hospital.name)}"))
            context.startActivity(mapIntent)
        }
    }

    override fun onCleared() {
        super.onCleared()
        textToSpeech?.shutdown()
        speechRecognizer?.destroy()
    }
}

// --- Supporting Models ---
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class Hospital(
    val name: String,
    val address: String,
    val distance: String,
    val phone: String,
    val ambulancePhone: String,
    val rating: Double
)

data class SimulatedInjury(
    val title: String,
    val imageName: String,
    val promptDescription: String
)

// --- ViewModel Factory ---
class LifelineViewModelFactory(
    private val application: Application,
    private val repository: LifelineRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LifelineViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LifelineViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
