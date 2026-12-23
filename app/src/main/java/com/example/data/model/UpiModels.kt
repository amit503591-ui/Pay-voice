package com.example.data.model

enum class ChimeTab(val label: String, val testTag: String) {
    HOME("Home", "tab_home"),
    HISTORY("History", "tab_history"),
    SOUNDS("Sounds", "tab_sounds"),
    APPS("Rules", "tab_apps"),
}

data class UpiAppInfo(
    val packageName: String,
    val displayName: String,
    val shortBadge: String,
    val description: String,
)

object SupportedUpiApps {
    const val GOOGLE_PAY = "com.google.android.apps.nbu.paisa.user"
    const val GPAY_BUSINESS = "com.google.android.apps.nbu.paisa.merchant"
    const val PHONEPE = "com.phonepe.app"
    const val PHONEPE_BUSINESS = "com.phonepe.app.business"
    const val PAYTM = "net.one97.paytm"
    const val PAYTM_BUSINESS = "com.paytm.business"
    const val BHIM = "in.org.npci.upiapp"
    const val BHARATPE = "com.bharatpe.app"
    const val AMAZON_PAY = "in.amazon.mShop.android.shopping"
    const val CRED = "com.dreamplug.androidapp"
    const val WHATSAPP = "com.whatsapp"
    const val NAVI = "com.naviapp"
    const val SUPER_MONEY = "money.super.payments"
    const val MOBIKWIK = "com.mobikwik_new"
    const val FREECHARGE = "com.freecharge.android"
    const val SLICE = "indwin.c3.shareapp"
    const val JUPITER = "money.jupiter"
    const val FI_MONEY = "com.epifi.paisa"
    const val FAMPAY = "com.fampay.in"
    const val HDFC_BANK = "com.snapwork.hdfc"
    const val PAYZAPP = "com.hdfcbank.payzapp"
    const val SBI_YONO = "com.sbi.lotusintouch"
    const val ICICI_IMOBILE = "com.csam.icici.bank.imobile"
    const val KOTAK_BANK = "com.msf.kbank.mobile"
    const val AXIS_MOBILE = "com.axis.mobile"
    const val BANK_SMS = "com.google.android.apps.messaging"
    const val SAMSUNG_SMS = "com.samsung.android.messaging"
    const val AOSP_SMS = "com.android.mms"

    val all: List<UpiAppInfo> = listOf(
        UpiAppInfo(GOOGLE_PAY, "Google Pay", "GPay", "Personal & UPI Lite credits"),
        UpiAppInfo(GPAY_BUSINESS, "GPay Business", "GPayB", "Merchant QR settlements"),
        UpiAppInfo(PHONEPE, "PhonePe", "Pe", "Instant wallet & bank credits"),
        UpiAppInfo(PHONEPE_BUSINESS, "PhonePe Business", "PeB", "Store soundbox notifications"),
        UpiAppInfo(PAYTM, "Paytm", "Ptm", "UPI & wallet payment alerts"),
        UpiAppInfo(PAYTM_BUSINESS, "Paytm for Business", "PtmB", "Merchant QR incoming alerts"),
        UpiAppInfo(BHIM, "BHIM UPI", "BHIM", "Direct NPCI bank transfers"),
        UpiAppInfo(BHARATPE, "BharatPe", "BPe", "Merchant QR & settlements"),
        UpiAppInfo(WHATSAPP, "WhatsApp Pay", "WA", "Chat-based UPI payments"),
        UpiAppInfo(AMAZON_PAY, "Amazon Pay", "Amz", "UPI & gift balance credits"),
        UpiAppInfo(CRED, "CRED Pay", "CRED", "UPI transfers & settlements"),
        UpiAppInfo(NAVI, "Navi UPI", "Navi", "Instant Navi UPI receipts"),
        UpiAppInfo(SUPER_MONEY, "super.money", "Sup", "UPI payments & rewards"),
        UpiAppInfo(MOBIKWIK, "MobiKwik", "MK", "Wallet & UPI credit alerts"),
        UpiAppInfo(FREECHARGE, "Freecharge", "FC", "UPI & merchant transfers"),
        UpiAppInfo(SLICE, "slice UPI", "Slc", "slice savings & UPI credits"),
        UpiAppInfo(JUPITER, "Jupiter", "Jup", "Digital bank UPI alerts"),
        UpiAppInfo(FI_MONEY, "Fi Money", "Fi", "Federal Bank UPI alerts"),
        UpiAppInfo(FAMPAY, "FamApp UPI", "Fam", "Teen & family UPI credits"),
        UpiAppInfo(HDFC_BANK, "HDFC Bank", "HDFC", "Account credit notifications"),
        UpiAppInfo(PAYZAPP, "PayZapp", "PZ", "HDFC wallet & UPI alerts"),
        UpiAppInfo(SBI_YONO, "SBI YONO", "SBI", "State Bank credit alerts"),
        UpiAppInfo(ICICI_IMOBILE, "iMobile Pay", "ICICI", "ICICI bank & UPI receipts"),
        UpiAppInfo(KOTAK_BANK, "Kotak Bank", "Ktk", "Kotak811 & bank credits"),
        UpiAppInfo(AXIS_MOBILE, "Axis Mobile", "Axis", "Axis Bank credit alerts"),
        UpiAppInfo(BANK_SMS, "Google Messages (SMS)", "SMS", "Bank credit SMS alerts"),
        UpiAppInfo(SAMSUNG_SMS, "Samsung Messages", "sSMS", "Bank credit SMS alerts"),
        UpiAppInfo(AOSP_SMS, "Default SMS App", "MMS", "Generic bank credit SMS"),
    )

    val defaultEnabledPackages: Set<String> = all.map { it.packageName }.toSet()

    // Non-payment apps ignored even when universal smart detection is active
    val excludedSystemPackages: Set<String> = setOf(
        "android",
        "com.android.systemui",
        "com.android.settings",
        "com.android.vending",
        "com.google.android.gms",
        "com.android.chrome",
        "com.google.android.youtube",
        "com.instagram.android",
        "com.twitter.android",
        "com.zhiliaoapp.musically",
    )

    fun findByPackage(pkg: String): UpiAppInfo? = all.firstOrNull { it.packageName == pkg }

    fun displayNameFor(pkg: String): String = findByPackage(pkg)?.displayName ?: when {
        pkg.contains("paisa", ignoreCase = true) || pkg.contains("tez", ignoreCase = true) -> "Google Pay"
        pkg.contains("phonepe", ignoreCase = true) -> "PhonePe"
        pkg.contains("paytm", ignoreCase = true) -> "Paytm"
        pkg.contains("bharatpe", ignoreCase = true) -> "BharatPe"
        pkg.contains("npci", ignoreCase = true) || pkg.contains("bhim", ignoreCase = true) -> "BHIM UPI"
        pkg.contains("whatsapp", ignoreCase = true) -> "WhatsApp Pay"
        pkg.contains("amazon", ignoreCase = true) -> "Amazon Pay"
        pkg.contains("mobikwik", ignoreCase = true) -> "MobiKwik"
        pkg.contains("freecharge", ignoreCase = true) -> "Freecharge"
        pkg.contains("hdfc", ignoreCase = true) -> "HDFC Bank"
        pkg.contains("sbi", ignoreCase = true) -> "SBI"
        pkg.contains("icici", ignoreCase = true) -> "ICICI Bank"
        pkg.contains("kotak", ignoreCase = true) || pkg.contains("kbank", ignoreCase = true) -> "Kotak Bank"
        pkg.contains("axis", ignoreCase = true) -> "Axis Bank"
        pkg.contains("pnb", ignoreCase = true) -> "PNB"
        pkg.contains("bob", ignoreCase = true) || pkg.contains("baroda", ignoreCase = true) -> "Bank of Baroda"
        pkg.contains("canara", ignoreCase = true) -> "Canara Bank"
        pkg.contains("indusind", ignoreCase = true) -> "IndusInd Bank"
        pkg.contains("messaging", ignoreCase = true) || pkg.contains("mms", ignoreCase = true) || pkg.contains("sms", ignoreCase = true) -> "Bank SMS"
        else -> "UPI / Bank App"
    }

    fun badgeFor(pkg: String): String = findByPackage(pkg)?.shortBadge ?: "UPI"
}

enum class ChimePreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationLabel: String,
) {
    EMERALD_PING("emerald_ping", "Emerald Ping", "Bright harmonic double chime", "0.7s"),
    CASH_REGISTER("cash_register", "Cash Register", "Classic shop counter cha-ching", "0.9s"),
    GOLD_COIN("gold_coin", "Gold Coin", "Crisp rising triple coin drop", "0.8s"),
    SOFT_BELL("soft_bell", "Temple Bell", "Warm resonant brass bell tone", "1.1s"),
    SHOP_CHIME("shop_chime", "Doorway Chime", "Gentle upbeat retail triad", "0.9s"),
    DIGITAL_PULSE("digital_pulse", "Digital Pulse", "Clean modern fintech arpeggio", "0.6s"),
    CUSTOM("custom_audio", "Custom Audio", "Your imported MP3 / WAV / OGG", "File");

    companion object {
        val builtInPresets: List<ChimePreset> = entries.filter { it != CUSTOM }

        fun fromId(id: String): ChimePreset = entries.firstOrNull { it.id == id } ?: EMERALD_PING
    }
}

enum class AppThemeMode(
    val id: String,
    val label: String,
) {
    LIGHT("light", "Light"),
    SYSTEM("system", "System"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String): AppThemeMode = entries.firstOrNull { it.id == id } ?: LIGHT
    }
}

enum class VoiceGender(
    val id: String,
    val label: String,
    val shortLabel: String,
) {
    FEMALE("female", "Female", "F"),
    MALE("male", "Male", "M"),
    AUTO("auto", "Auto", "Auto");

    companion object {
        fun fromId(id: String): VoiceGender = entries.firstOrNull { it.id == id } ?: FEMALE
    }
}

/**
 * All 22 official languages listed under the Eighth Schedule of the Constitution of India,
 * plus English (India) and English (US).
 */
enum class VoiceLanguage(
    val tag: String,
    val shortCode: String,
    val label: String,
    val englishName: String,
    val currencyWord: String,
    val customerWord: String,
    val defaultTemplate: String,
    val isEighthSchedule: Boolean,
    val fallbackTag: String = "en-IN",
) {
    // Primary quick-access languages
    EN_IN("en-IN", "EN", "English (India)", "English (India)", "rupees", "a customer", "Received {amount} on {app} from {payer}", false, "en-IN"),
    HI_IN("hi-IN", "HI", "हिन्दी", "Hindi", "रुपये", "ग्राहक", "{app} पर {payer} से {amount} प्राप्त हुए", true, "en-IN"),

    // Remaining 21 Eighth Schedule languages (alphabetical by English name)
    AS_IN("as-IN", "AS", "অসমীয়া", "Assamese", "টকা", "গ্ৰাহক", "{app} ত {payer} ৰ পৰা {amount} পোৱা গৈছে", true, "bn-IN"),
    BN_IN("bn-IN", "BN", "বাংলা", "Bengali", "টাকা", "গ্রাহক", "{app} এ {payer} থেকে {amount} পাওয়া গেছে", true, "hi-IN"),
    BRX_IN("brx-IN", "BRX", "बड़ो", "Bodo", "रां", "बायगिरि", "{app} आव {payer} निफ्राय {amount} मोनबाय", true, "hi-IN"),
    DOI_IN("doi-IN", "DOI", "डोगरी", "Dogri", "रुपये", "गाहक", "{app} पर {payer} कोला {amount} मिले", true, "hi-IN"),
    GU_IN("gu-IN", "GU", "ગુજરાતી", "Gujarati", "રૂપિયા", "ગ્રાહક", "{app} પર {payer} તરફથી {amount} મળ્યા", true, "hi-IN"),
    KN_IN("kn-IN", "KN", "ಕನ್ನಡ", "Kannada", "ರೂಪಾಯಿ", "ಗ್ರಾಹಕ", "{app} ನಲ್ಲಿ {payer} ಅವರಿಂದ {amount} ಸ್ವೀಕರಿಸಲಾಗಿದೆ", true, "en-IN"),
    KS_IN("ks-IN", "KS", "کٲشُر", "Kashmiri", "روپے", "گاہک", "{app} پؠٹھ {payer} نش {amount} مِلیے", true, "ur-IN"),
    KOK_IN("kok-IN", "KOK", "कोंकणी", "Konkani", "रुपया", "गिरायक", "{app} चेर {payer} कडल्यान {amount} मेळ्ळे", true, "mr-IN"),
    MAI_IN("mai-IN", "MAI", "मैथिली", "Maithili", "रुपैया", "ग्राहक", "{app} पर {payer} सँ {amount} प्राप्त भेल", true, "hi-IN"),
    ML_IN("ml-IN", "ML", "മലയാളം", "Malayalam", "രൂപ", "ഉപഭോക്താവ്", "{app} വഴി {payer} ൽ നിന്ന് {amount} ലഭിച്ചു", true, "en-IN"),
    MNI_IN("mni-IN", "MNI", "মৈতৈলোন্", "Manipuri (Meitei)", "লুপা", "কস্তমার", "{app} দা {payer} দগী {amount} ফংলে", true, "bn-IN"),
    MR_IN("mr-IN", "MR", "मराठी", "Marathi", "रुपये", "ग्राहक", "{app} वर {payer} कडून {amount} प्राप्त झाले", true, "hi-IN"),
    NE_IN("ne-IN", "NE", "नेपाली", "Nepali", "रुपैयाँ", "ग्राहक", "{app} मा {payer} बाट {amount} प्राप्त भयो", true, "hi-IN"),
    OR_IN("or-IN", "OR", "ଓଡ଼ିଆ", "Odia", "ଟଙ୍କା", "ଗ୍ରାହକ", "{app} ରେ {payer} ଙ୍କ ଠାରୁ {amount} ମିଳିଲା", true, "hi-IN"),
    PA_IN("pa-IN", "PA", "ਪੰਜਾਬੀ", "Punjabi", "ਰੁਪਏ", "ਗਾਹਕ", "{app} ਤੇ {payer} ਵੱਲੋਂ {amount} ਪ੍ਰਾਪਤ ਹੋਏ", true, "hi-IN"),
    SA_IN("sa-IN", "SA", "संस्कृतम्", "Sanskrit", "रूप्यकाणि", "ग्राहकः", "{app} द्वारेण {payer} सकाशात् {amount} प्राप्तानि", true, "hi-IN"),
    SAT_IN("sat-IN", "SAT", "ᱥᱟᱱᱛᱟᱲᱤ", "Santali", "ᱴᱟᱠᱟ", "ᱠᱤᱨᱤᱧᱤᱭᱟᱹ", "{app} ᱨᱮ {payer} ᱴᱷᱮᱱ ᱠᱷᱚᱱ {amount} ᱧᱟᱢ ᱮᱱᱟ", true, "hi-IN"),
    SD_IN("sd-IN", "SD", "سنڌي", "Sindhi", "رپيا", "گراهڪ", "{app} تي {payer} کان {amount} مليا", true, "ur-IN"),
    TA_IN("ta-IN", "TA", "தமிழ்", "Tamil", "ரூபாய்", "வாடிக்கையாளர்", "{app} வழியாக {payer} இடமிருந்து {amount} பெறப்பட்டது", true, "en-IN"),
    TE_IN("te-IN", "TE", "తెలుగు", "Telugu", "రూపాయలు", "కస్టమర్", "{app} ద్వారా {payer} నుండి {amount} అందింది", true, "en-IN"),
    UR_IN("ur-IN", "UR", "اردو", "Urdu", "روپے", "گاہک", "{app} پر {payer} سے {amount} موصول ہوئے", true, "hi-IN"),

    // International English
    EN_US("en-US", "US", "English (US)", "English (US)", "rupees", "a customer", "Received {amount} on {app} from {payer}", false, "en-IN");

    companion object {
        val primaryLanguages: List<VoiceLanguage> = listOf(EN_IN, HI_IN)
        val eighthScheduleLanguages: List<VoiceLanguage> = entries.filter { it.isEighthSchedule }
        val allBuiltInTemplates: Set<String> = entries.map { it.defaultTemplate }.toSet()

        fun fromTag(tag: String): VoiceLanguage = entries.firstOrNull { it.tag.equals(tag, ignoreCase = true) } ?: EN_IN
    }
}

data class VoiceStatusInfo(
    val activeVoiceName: String = "",
    val languageTag: String = VoiceLanguage.EN_IN.tag,
    val resolvedLanguageTag: String = VoiceLanguage.EN_IN.tag,
    val requestedGender: VoiceGender = VoiceGender.FEMALE,
    val matchedGenderVoice: Boolean = false,
    val availableCountForLocale: Int = 0,
    val usingPitchFallback: Boolean = false,
    val usingLanguageFallback: Boolean = false,
    val ttsReady: Boolean = false,
)

data class AlertSettings(
    val isListeningEnabled: Boolean = true,
    val listenAllAppsMode: Boolean = true,
    val themeMode: String = AppThemeMode.LIGHT.id,
    val batterySaverEnabled: Boolean = false,
    val githubRepoSlug: String = DEFAULT_GITHUB_REPO,
    val selectedChimeId: String = ChimePreset.EMERALD_PING.id,
    val customAudioUri: String? = null,
    val customAudioName: String? = null,
    val voiceEnabled: Boolean = true,
    val voiceTemplate: String = DEFAULT_VOICE_TEMPLATE,
    val voiceLanguageTag: String = VoiceLanguage.EN_IN.tag,
    val voiceGender: String = VoiceGender.FEMALE.id,
    val voiceRate: Float = 1.0f,
    val voicePitch: Float = 1.05f,
    val alertVolume: Float = 0.9f,
    val useAlarmStream: Boolean = true,
    val vibrateEnabled: Boolean = true,
    val postSummaryNotification: Boolean = true,
    val quietHoursEnabled: Boolean = false,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 7,
    val enabledAppPackages: Set<String> = SupportedUpiApps.defaultEnabledPackages,
    val hasSeenListenerDisclosure: Boolean = false,
) {
    companion object {
        const val DEFAULT_VOICE_TEMPLATE = "Received {amount} on {app} from {payer}"
        const val DEFAULT_HINDI_TEMPLATE = "{app} पर {payer} से {amount} प्राप्त हुए"
        const val DEFAULT_GITHUB_REPO = "amit503591-ui/Pay-voice"
        const val DEFAULT_GITHUB_REPO_URL = "https://github.com/amit503591-ui/Pay-voice"
    }
}

data class ParsedPayment(
    val amountPaise: Long,
    val payerName: String,
    val appPackage: String,
    val appName: String,
    val rawText: String,
)

data class PlaybackPulseEvent(
    val seq: Long = 0L,
    val amountPaise: Long = 0L,
    val payerName: String = "",
    val appName: String = "",
    val soundLabel: String = "",
    val isTest: Boolean = false,
    val timestampMs: Long = 0L,
)
