package io.github.krasnosvar.allyearcalendar

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * FOSS flavor monetization: all Pro features unlocked out of the box,
 * with voluntary external donation links.
 */
class MonetizationManagerImpl(
    @Suppress("UNUSED_PARAMETER") context: Context,
) : MonetizationManager {

    private val _isProUnlocked = MutableStateFlow(true)
    override val isProUnlocked: StateFlow<Boolean> =
        _isProUnlocked.asStateFlow()

    override val supportsInAppPurchase: Boolean = false

    override val externalDonationLinks: List<DonationLink> = listOf(
        DonationLink(
            title = "Ko-fi",
            subtitle = "One-time tips (USD, cards / PayPal, 0% fee)",
            url = "https://ko-fi.com/denkras",
        ),
        DonationLink(
            title = "Patreon",
            subtitle = "Monthly membership tiers (USD)",
            url = "https://patreon.com/denkras",
        ),
        DonationLink(
            title = "Liberapay",
            subtitle = "Recurring open-source donations (0% fee)",
            url = "https://liberapay.com/denkras",
        ),
        DonationLink(
            title = "Boosty",
            subtitle = "RU & CIS cards (one-time & monthly)",
            url = "https://boosty.to/krasnosvar",
        ),
        DonationLink(
            title = "Tribute (Telegram)",
            subtitle = "Telegram Mini App (RUB / Crypto)",
            url = "https://t.me/tribute/app?startapp=dW5Q",
        ),
        DonationLink(
            title = "Tribute (Web)",
            subtitle = "Web donation page (RUB / Crypto)",
            url = "https://web.tribute.tg/d/W5Q",
        ),
        DonationLink(
            title = "Crypto (USDT / ETH / BTC)",
            subtitle = "Self-custody wallet addresses in DONATE.md",
            url = "https://github.com/krasnosvar/all_year_calendar/" +
                "blob/main/DONATE.md",
        ),
    )

    override fun triggerUpgradeOrSupport(activity: Activity) {
        val items = externalDonationLinks.map { link ->
            "${link.title} - ${link.subtitle}"
        }.toTypedArray()

        AlertDialog.Builder(activity)
            .setTitle("Support Development / Поддержать разработку")
            .setItems(items) { _, which ->
                val link = externalDonationLinks[which]
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(link.url),
                )
                try {
                    activity.startActivity(intent)
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(
                        activity,
                        "No browser found to open link",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }
}
