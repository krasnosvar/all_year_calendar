package io.github.krasnosvar.allyearcalendar

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Play flavor: every feature is unlocked and free. There is no billing
 * library and no external donation links, which keeps the listing
 * compliant with Google Play payment policy.
 */
class MonetizationManagerImpl(
    @Suppress("UNUSED_PARAMETER") context: Context,
) : MonetizationManager {

    private val _isProUnlocked = MutableStateFlow(true)
    override val isProUnlocked: StateFlow<Boolean> =
        _isProUnlocked.asStateFlow()

    override val supportsInAppPurchase: Boolean = false
    override val externalDonationLinks: List<DonationLink> = emptyList()

    override fun triggerUpgradeOrSupport(activity: Activity) {
        // Nothing to upgrade: all features are already available.
    }
}
