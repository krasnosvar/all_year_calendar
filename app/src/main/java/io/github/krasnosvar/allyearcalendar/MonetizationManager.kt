package io.github.krasnosvar.allyearcalendar

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.StateFlow

data class DonationLink(
    val title: String,
    val subtitle: String,
    val url: String,
)

/**
 * Abstraction for flavor-specific monetization and support actions.
 */
interface MonetizationManager {
    val isProUnlocked: StateFlow<Boolean>
    val supportsInAppPurchase: Boolean
    val externalDonationLinks: List<DonationLink>
    fun triggerUpgradeOrSupport(activity: Activity)
}

/**
 * Global holder for the active MonetizationManager instance.
 */
object Monetization {
    @Volatile
    private var instance: MonetizationManager? = null

    val manager: MonetizationManager
        get() = instance ?: error(
            "Monetization.init(context) must be called first"
        )

    fun init(context: Context) {
        if (instance == null) {
            synchronized(this) {
                if (instance == null) {
                    instance = MonetizationManagerImpl(
                        context.applicationContext
                    )
                }
            }
        }
    }
}
