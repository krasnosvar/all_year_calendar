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
            title = "GitHub Sponsors",
            subtitle = "Monthly or one-time sponsorship",
            url = "https://github.com/sponsors/krasnosvar",
        ),
        DonationLink(
            title = "Patreon",
            subtitle = "Support ongoing development",
            url = "https://www.patreon.com/krasnosvar",
        ),
        DonationLink(
            title = "Boosty",
            subtitle = "Support via Boosty",
            url = "https://boosty.to/krasnosvar",
        ),
        DonationLink(
            title = "Ko-fi",
            subtitle = "Buy me a coffee",
            url = "https://ko-fi.com/krasnosvar",
        ),
        DonationLink(
            title = "Liberapay",
            subtitle = "Recurring open-source donations",
            url = "https://liberapay.com/krasnosvar",
        ),
        DonationLink(
            title = "PayPal",
            subtitle = "Direct PayPal donation",
            url = "https://www.paypal.com/donate",
        ),
        DonationLink(
            title = "Crypto / DONATE.md",
            subtitle = "BTC, ETH, XMR and other wallets",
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
