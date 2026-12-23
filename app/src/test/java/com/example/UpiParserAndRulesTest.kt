package com.example

import com.example.audio.ChimeSynthesizer
import com.example.data.local.AlertRuleEntity
import com.example.data.model.AlertSettings
import com.example.data.model.ChimePreset
import com.example.data.model.SupportedUpiApps
import com.example.parser.UpiNotificationParser
import com.example.service.UpiNotificationListenerService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpiParserAndRulesTest {

    @Test
    fun parsesGooglePayIncomingCredit() {
        val result = UpiNotificationParser.parse(
            packageName = SupportedUpiApps.GOOGLE_PAY,
            title = "Amit Sharma paid you ₹500",
            text = "Deposited to HDFC Bank •••• 1234",
        )
        assertNotNull(result)
        assertEquals(50000L, result?.amountPaise)
        assertEquals("Amit Sharma", result?.payerName)
        assertEquals("Google Pay", result?.appName)
    }

    @Test
    fun parsesPhonePeDecimalAmountWithCommas() {
        val result = UpiNotificationParser.parse(
            packageName = SupportedUpiApps.PHONEPE,
            title = "Money Received!",
            text = "Received ₹1,250.50 from Priya Nair via UPI",
        )
        assertNotNull(result)
        assertEquals(125050L, result?.amountPaise)
        assertEquals("Priya Nair", result?.payerName)
    }

    @Test
    fun parsesBankSmsCredit() {
        val result = UpiNotificationParser.parse(
            packageName = SupportedUpiApps.BANK_SMS,
            title = "AD-HDFCBK",
            text = "Your A/c XX4321 is credited with Rs. 2,400.00 on 22-12-26 by Rahul Verma.",
        )
        assertNotNull(result)
        assertEquals(240000L, result?.amountPaise)
        assertEquals("Rahul Verma", result?.payerName)
    }

    @Test
    fun ignoresOutgoingDebitsAndPromos() {
        assertNull(
            UpiNotificationParser.parse(
                packageName = SupportedUpiApps.PHONEPE,
                title = "Payment Successful",
                text = "Paid to Chai Corner ₹40 via UPI",
            ),
        )
        assertNull(
            UpiNotificationParser.parse(
                packageName = SupportedUpiApps.PAYTM,
                title = "Cashback Offer",
                text = "Win up to ₹100 cashback on your next recharge",
            ),
        )
        assertNull(
            UpiNotificationParser.parse(
                packageName = SupportedUpiApps.GOOGLE_PAY,
                title = "Collect Request",
                text = "Unknown user requested ₹999 from you",
            ),
        )
    }

    @Test
    fun selectsMostSpecificHighestRule() {
        val generalHigh = AlertRuleEntity(
            id = 1,
            name = "Big Payment",
            minAmountRupees = 1000.0,
            appPackageFilter = null,
            chimeId = ChimePreset.CASH_REGISTER.id,
        )
        val phonePeSpecific = AlertRuleEntity(
            id = 2,
            name = "PhonePe Store",
            minAmountRupees = 0.0,
            appPackageFilter = SupportedUpiApps.PHONEPE,
            chimeId = ChimePreset.GOLD_COIN.id,
        )
        val rules = listOf(generalHigh, phonePeSpecific)

        val gpayBig = UpiNotificationListenerService.selectBestRule(
            rules,
            SupportedUpiApps.GOOGLE_PAY,
            1500.0,
        )
        assertEquals(1L, gpayBig?.id)

        val phonePeAny = UpiNotificationListenerService.selectBestRule(
            rules,
            SupportedUpiApps.PHONEPE,
            500.0,
        )
        assertEquals(2L, phonePeAny?.id)

        val gpaySmall = UpiNotificationListenerService.selectBestRule(
            rules,
            SupportedUpiApps.GOOGLE_PAY,
            200.0,
        )
        assertNull(gpaySmall)
    }

    @Test
    fun evaluatesOvernightQuietHoursCorrectly() {
        val overnight = AlertSettings(quietHoursEnabled = true, quietStartHour = 23, quietEndHour = 7)
        assertTrue(UpiNotificationListenerService.isWithinQuietHours(overnight, nowHour = 23))
        assertTrue(UpiNotificationListenerService.isWithinQuietHours(overnight, nowHour = 2))
        assertFalse(UpiNotificationListenerService.isWithinQuietHours(overnight, nowHour = 7))
        assertFalse(UpiNotificationListenerService.isWithinQuietHours(overnight, nowHour = 14))
    }

    @Test
    fun synthesizerGeneratesValidNonSilentSamplesForAllPresets() {
        ChimePreset.builtInPresets.forEach { preset ->
            val samples = ChimeSynthesizer.buildPcmSamples(preset, volume = 0.9f)
            assertTrue("Preset ${preset.id} should have audio samples", samples.size > 10000)
            val peak = samples.maxOf { kotlin.math.abs(it.toInt()) }
            assertTrue("Preset ${preset.id} peak should be audible", peak > 5000)
        }
    }

    @Test
    fun infersVoiceGenderWithoutConfusingFemaleForMale() {
        assertEquals(
            com.example.data.model.VoiceGender.FEMALE,
            com.example.audio.AlertAudioEngine.inferGenderFromName("hi-in-x-hia-female"),
        )
        assertEquals(
            com.example.data.model.VoiceGender.FEMALE,
            com.example.audio.AlertAudioEngine.inferGenderFromName("en-in-x-ena-local"),
        )
        assertEquals(
            com.example.data.model.VoiceGender.MALE,
            com.example.audio.AlertAudioEngine.inferGenderFromName("hi-in-x-hib-male"),
        )
        assertEquals(
            com.example.data.model.VoiceGender.MALE,
            com.example.audio.AlertAudioEngine.inferGenderFromName("en-in-x-end-local"),
        )
    }

    @Test
    fun selectsDistinctVoicesForHindiMaleAndFemale() {
        val voices = listOf(
            com.example.audio.AlertAudioEngine.VoiceCandidate("hi-in-x-hia-local", "hi", "IN", false),
            com.example.audio.AlertAudioEngine.VoiceCandidate("hi-in-x-hib-local", "hi", "IN", false),
            com.example.audio.AlertAudioEngine.VoiceCandidate("en-in-x-ena-local", "en", "IN", false),
        )
        val (femaleIdx, femaleMatched, femaleFallback) = com.example.audio.AlertAudioEngine.selectCandidateIndex(
            voices,
            targetLanguage = "hi",
            targetCountry = "IN",
            desiredGender = com.example.data.model.VoiceGender.FEMALE,
        )
        val (maleIdx, maleMatched, maleFallback) = com.example.audio.AlertAudioEngine.selectCandidateIndex(
            voices,
            targetLanguage = "hi",
            targetCountry = "IN",
            desiredGender = com.example.data.model.VoiceGender.MALE,
        )
        assertEquals(0, femaleIdx)
        assertTrue(femaleMatched)
        assertFalse(femaleFallback)
        assertEquals(1, maleIdx)
        assertTrue(maleMatched)
        assertFalse(maleFallback)
    }

    @Test
    fun appliesPitchFallbackWhenOnlyOneVoiceExists() {
        val singleVoice = listOf(
            com.example.audio.AlertAudioEngine.VoiceCandidate("en-in-x-generic", "en", "IN", false),
        )
        val (_, matched, usingFallback) = com.example.audio.AlertAudioEngine.selectCandidateIndex(
            singleVoice,
            targetLanguage = "en",
            targetCountry = "IN",
            desiredGender = com.example.data.model.VoiceGender.MALE,
        )
        assertFalse(matched)
        assertTrue(usingFallback)
        val malePitch = com.example.audio.AlertAudioEngine.computeEffectivePitch(
            1.0f,
            com.example.data.model.VoiceGender.MALE,
            usingPitchFallback = true,
        )
        val femalePitch = com.example.audio.AlertAudioEngine.computeEffectivePitch(
            1.0f,
            com.example.data.model.VoiceGender.FEMALE,
            usingPitchFallback = true,
        )
        assertTrue(malePitch < 0.95f)
        assertTrue(femalePitch > 1.05f)
    }

    @Test
    fun includesAll22EighthScheduleLanguagesOfIndia() {
        val eighthSchedule = com.example.data.model.VoiceLanguage.eighthScheduleLanguages
        assertEquals(22, eighthSchedule.size)
        val expectedNames = setOf(
            "Assamese", "Bengali", "Bodo", "Dogri", "Gujarati", "Hindi",
            "Kannada", "Kashmiri", "Konkani", "Maithili", "Malayalam",
            "Manipuri (Meitei)", "Marathi", "Nepali", "Odia", "Punjabi",
            "Sanskrit", "Santali", "Sindhi", "Tamil", "Telugu", "Urdu",
        )
        assertEquals(expectedNames, eighthSchedule.map { it.englishName }.toSet())
        eighthSchedule.forEach { lang ->
            assertTrue("Template missing {amount} for ${lang.englishName}", lang.defaultTemplate.contains("{amount}"))
        }
    }

    @Test
    fun universalSmartModeDetectsUnknownUpiBankAppsButBlocksSystemNoise() {
        val settings = AlertSettings(listenAllAppsMode = true)
        assertTrue(UpiNotificationListenerService.shouldInspectPackage("com.regional.bank.upi", settings))
        assertTrue(UpiNotificationListenerService.shouldInspectPackage(SupportedUpiApps.PHONEPE, settings))
        assertFalse(UpiNotificationListenerService.shouldInspectPackage("com.android.chrome", settings))
        assertFalse(UpiNotificationListenerService.shouldInspectPackage("com.android.systemui", settings))

        val strictSettings = settings.copy(listenAllAppsMode = false)
        assertFalse(UpiNotificationListenerService.shouldInspectPackage("com.regional.bank.upi", strictSettings))
    }

    @Test
    fun restrictsCustomAudioUriSchemeToContentOnly() {
        assertTrue(com.example.audio.AlertAudioEngine.isAllowedAudioUriScheme("content"))
        assertTrue(com.example.audio.AlertAudioEngine.isAllowedAudioUriScheme("CONTENT"))
        assertFalse(com.example.audio.AlertAudioEngine.isAllowedAudioUriScheme("file"))
        assertFalse(com.example.audio.AlertAudioEngine.isAllowedAudioUriScheme("https"))
        assertFalse(com.example.audio.AlertAudioEngine.isAllowedAudioUriScheme("http"))
        assertFalse(com.example.audio.AlertAudioEngine.isAllowedAudioUriScheme("javascript"))
        assertFalse(com.example.audio.AlertAudioEngine.isAllowedAudioUriScheme(null))
    }

    @Test
    fun truncatesOversizedNotificationsAndStripsControlChars() {
        val oversized = "Received ₹750 from Karan\u0000\u0007 " + "x".repeat(5000)
        val parsed = UpiNotificationParser.parse(SupportedUpiApps.BHIM, null, oversized)
        assertNotNull(parsed)
        assertEquals(75000L, parsed?.amountPaise)
        assertFalse(parsed!!.rawText.contains('\u0000'))
        assertTrue(parsed.rawText.length <= 240)
    }

    @Test
    fun ignoresOngoingAndGroupSummaryNotifications() {
        assertTrue(UpiNotificationListenerService.isNonAlertNotification(android.app.Notification.FLAG_ONGOING_EVENT))
        assertTrue(UpiNotificationListenerService.isNonAlertNotification(android.app.Notification.FLAG_GROUP_SUMMARY))
        assertFalse(UpiNotificationListenerService.isNonAlertNotification(0))
    }

    @Test
    fun validatesUpdateCheckerSlugsUrlsAndSemver() {
        assertEquals(com.example.data.model.AppThemeMode.LIGHT, com.example.data.model.AppThemeMode.fromId("unknown"))
        assertTrue(com.example.update.UpdateChecker.isValidRepoSlug(com.example.data.model.AlertSettings.DEFAULT_GITHUB_REPO))
        assertTrue(com.example.update.UpdateChecker.isSafeReleaseUrl(com.example.data.model.AlertSettings.DEFAULT_GITHUB_REPO_URL))
        assertTrue(com.example.update.UpdateChecker.isValidRepoSlug("amit503591/chimepay"))
        assertFalse(com.example.update.UpdateChecker.isValidRepoSlug("bad repo; rm -rf /"))
        assertFalse(com.example.update.UpdateChecker.isValidRepoSlug("../evil/repo"))
        assertTrue(com.example.update.UpdateChecker.isSafeReleaseUrl("https://github.com/user/chimepay/releases/tag/v1.0.2"))
        assertFalse(com.example.update.UpdateChecker.isSafeReleaseUrl("http://github.com/user/chimepay/releases/tag/v1.0.2"))
        assertFalse(com.example.update.UpdateChecker.isSafeReleaseUrl("https://evil.example/chimepay.apk"))
        assertTrue(com.example.update.UpdateChecker.isNewerVersion("1.0", "v1.0.1"))
        assertTrue(com.example.update.UpdateChecker.isNewerVersion("1.0.9", "v1.1.0"))
        assertFalse(com.example.update.UpdateChecker.isNewerVersion("1.2.0", "v1.2"))
        assertFalse(com.example.update.UpdateChecker.isNewerVersion("2.0", "v1.9.9"))
    }

    @Test
    fun checksDirectApkAssetUrlSafely() {
        assertTrue(
            com.example.update.UpdateChecker.isSafeReleaseUrl(
                "https://github.com/amit503591-ui/Pay-voice/releases/download/v1.0.2/ChimePay-v1.0.2-signed.apk",
            ),
        )
        assertFalse(
            com.example.update.UpdateChecker.isSafeReleaseUrl(
                "https://user@github.com/amit503591-ui/Pay-voice/releases/download/v1.0.2/app.apk",
            ),
        )
    }
}
