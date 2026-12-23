package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class LegalDocumentType(val title: String, val effectiveDate: String) {
    PRIVACY_POLICY("Privacy Policy", "Effective December 22, 2026"),
    TERMS_OF_SERVICE("Terms of Service", "Effective December 22, 2026"),
}

data class LegalSection(
    val heading: String,
    val body: String,
)

object LegalPoliciesContent {
    val privacyPolicySections: List<LegalSection> = listOf(
        LegalSection(
            heading = "1. Local-Only Notification Processing",
            body = "ChimePay uses Android Notification Access strictly on your device to recognize incoming UPI and bank credit notifications and play your chosen audio chime or spoken voice announcement. Notification text, payer names, and payment amounts never leave your phone and are never uploaded to any external server.",
        ),
        LegalSection(
            heading = "2. Data Stored on Your Device",
            body = "Your alert history, custom sound rules, voice preferences, theme choice, and battery settings are stored locally inside the app's private storage. Android cloud backup and device-to-device data transfer are disabled (allowBackup=\"false\") so financial alert logs remain confined to your device.",
        ),
        LegalSection(
            heading = "3. Permissions & Why They Are Used",
            body = "• Notification Access (Optional, User-Enabled): Reads incoming payment notifications on-device to trigger instant audio alerts.\n• Post Notifications (Optional, Android 13+): Shows silent summary alert banners with private lock-screen masking.\n• Vibration: Provides a tactile pulse when a payment alert plays.\n• Internet (On-Demand Only): Used exclusively over encrypted HTTPS when you tap Check for Updates in Settings to verify whether a newer app version is available. No personal or payment data is sent.\n• No SMS reading, location, camera, microphone, or broad storage permissions are requested.",
        ),
        LegalSection(
            heading = "4. Custom Audio Files",
            body = "When you import a custom chime, ChimePay uses Android's standard Document Picker to access only the specific audio file you choose via a scoped content:// URI. ChimePay cannot browse your other files or photos.",
        ),
        LegalSection(
            heading = "5. No Ads, Tracking, or Data Sharing",
            body = "ChimePay contains no advertisements, no third-party analytics SDKs, and no behavioral tracking. We do not collect, sell, rent, or share any personal or financial information.",
        ),
        LegalSection(
            heading = "6. Your Controls & Data Deletion",
            body = "You can pause listening at any time, toggle individual apps on or off, delete single history entries, clear all alert logs from the History tab, or revoke Notification Access in Android Settings. Uninstalling ChimePay permanently deletes all locally stored data.",
        ),
        LegalSection(
            heading = "7. Children's Privacy & Updates",
            body = "ChimePay is designed for general merchant and personal payment alert utility use and does not knowingly collect personal information from children. Any material updates to this policy will be reflected in future app releases.",
        ),
    )

    val termsOfServiceSections: List<LegalSection> = listOf(
        LegalSection(
            heading = "1. Acceptance of Terms",
            body = "By installing or using ChimePay, you agree to these Terms of Service. If you do not agree, please discontinue use and uninstall the app.",
        ),
        LegalSection(
            heading = "2. Informational Sound Alert Utility Only",
            body = "ChimePay is an audio notification helper only. It is not a bank, payment gateway, wallet, or UPI service, and it does not process, transfer, hold, or verify funds.",
        ),
        LegalSection(
            heading = "3. Verify Payments Independently",
            body = "Notification delivery can be delayed, silenced, altered, or blocked by Android battery optimization, Do Not Disturb settings, network issues, or third-party app updates. Always confirm settled payments directly in your official UPI app or bank statement before releasing goods or services.",
        ),
        LegalSection(
            heading = "4. Independence & Trademarks",
            body = "All third-party app and bank names referenced in ChimePay (such as Google Pay, PhonePe, Paytm, BHIM, BharatPe, and others) belong to their respective owners. ChimePay is independent and is not affiliated with, endorsed by, or sponsored by any payment provider or bank.",
        ),
        LegalSection(
            heading = "5. Acceptable Use & Device Security",
            body = "You agree to use ChimePay only on devices you own or are authorized to manage, and to comply with applicable local laws regarding audio announcements and privacy in public or retail spaces. You are responsible for keeping your device lock screen and app updates secure.",
        ),
        LegalSection(
            heading = "6. Software Updates",
            body = "Optional updates discovered through Check for Updates are delivered via HTTPS links and verified by Android's package installer before replacing an older version signed with the same certificate.",
        ),
        LegalSection(
            heading = "7. Disclaimer & Limitation of Liability",
            body = "ChimePay is provided \"as is\" without warranties of uninterrupted or error-free operation. To the maximum extent permitted by law, the developer is not liable for missed or incorrect audio alerts, fraudulent notifications, or financial losses arising from reliance on notification alerts alone.",
        ),
    )

    fun sectionsFor(type: LegalDocumentType): List<LegalSection> = when (type) {
        LegalDocumentType.PRIVACY_POLICY -> privacyPolicySections
        LegalDocumentType.TERMS_OF_SERVICE -> termsOfServiceSections
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDocumentSheet(
    documentType: LegalDocumentType,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sections = LegalPoliciesContent.sectionsFor(documentType)
    val icon = when (documentType) {
        LegalDocumentType.PRIVACY_POLICY -> Icons.Rounded.PrivacyTip
        LegalDocumentType.TERMS_OF_SERVICE -> Icons.Rounded.Description
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .testTag(
                    if (documentType == LegalDocumentType.PRIVACY_POLICY) {
                        "privacy_policy_sheet"
                    } else {
                        "terms_of_service_sheet"
                    },
                ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                ) {
                    Text(
                        text = documentType.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "ChimePay • ${documentType.effectiveDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_legal_sheet_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(sections, key = { it.heading }) { section ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = section.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
