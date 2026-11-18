package io.github.krasnosvar.allyearcalendar

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.pm.ApplicationInfo
import android.widget.Toast
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Play Store flavor monetization backed by Google Play Billing Library.
 */
class MonetizationManagerImpl(
    private val context: Context,
) : MonetizationManager {

    private companion object {
        const val PREFS_NAME = "play_billing_prefs"
        const val KEY_PRO_UNLOCKED = "is_pro_unlocked"
        const val PRODUCT_ID_PRO = "pro_unlock"
    }

    private val prefs = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    private val _isProUnlocked = MutableStateFlow(
        prefs.getBoolean(KEY_PRO_UNLOCKED, false)
    )
    override val isProUnlocked: StateFlow<Boolean> =
        _isProUnlocked.asStateFlow()

    override val supportsInAppPurchase: Boolean = true
    override val externalDonationLinks: List<DonationLink> = emptyList()

    private val purchasesUpdatedListener =
        PurchasesUpdatedListener { billingResult, purchases ->
            if (billingResult.responseCode ==
                BillingClient.BillingResponseCode.OK &&
                purchases != null
            ) {
                purchases.forEach { handlePurchase(it) }
            }
        }

    private val billingClient: BillingClient =
        BillingClient.newBuilder(context)
            .setListener(purchasesUpdatedListener)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .build()

    init {
        connectAndRestore()
    }

    private fun connectAndRestore(onReady: (() -> Unit)? = null) {
        if (billingClient.isReady) {
            queryExistingPurchases()
            onReady?.invoke()
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(
                    billingResult: BillingResult,
                ) {
                    if (billingResult.responseCode ==
                        BillingClient.BillingResponseCode.OK
                    ) {
                        queryExistingPurchases()
                        onReady?.invoke()
                    }
                }

                override fun onBillingServiceDisconnected() {
                    // Connection will be retried on next user action.
                }
            }
        )
    }

    private fun queryExistingPurchases() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode ==
                BillingClient.BillingResponseCode.OK
            ) {
                val owned = purchases.any { purchase ->
                    purchase.products.contains(PRODUCT_ID_PRO) &&
                        purchase.purchaseState ==
                        Purchase.PurchaseState.PURCHASED
                }
                if (owned) {
                    purchases.forEach { handlePurchase(it) }
                }
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (!purchase.products.contains(PRODUCT_ID_PRO)) return
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) {
            return
        }
        setProUnlocked(true)
        if (!purchase.isAcknowledged) {
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(ackParams) { }
        }
    }

    private fun setProUnlocked(unlocked: Boolean) {
        prefs.edit().putBoolean(KEY_PRO_UNLOCKED, unlocked).apply()
        _isProUnlocked.value = unlocked
    }

    override fun triggerUpgradeOrSupport(activity: Activity) {
        if (!billingClient.isReady) {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(
                        billingResult: BillingResult,
                    ) {
                        if (billingResult.responseCode ==
                            BillingClient.BillingResponseCode.OK
                        ) {
                            launchPurchaseFlow(activity)
                        } else {
                            showFallbackDialog(activity)
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        showFallbackDialog(activity)
                    }
                }
            )
            return
        }
        launchPurchaseFlow(activity)
    }

    private fun launchPurchaseFlow(activity: Activity) {
        val product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(PRODUCT_ID_PRO)
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(product))
            .build()

        billingClient.queryProductDetailsAsync(params) { result, list ->
            if (result.responseCode ==
                BillingClient.BillingResponseCode.OK &&
                list.isNotEmpty()
            ) {
                val details = list.first()
                val productParams = BillingFlowParams.ProductDetailsParams
                    .newBuilder()
                    .setProductDetails(details)
                    .build()
                val flowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(listOf(productParams))
                    .build()
                activity.runOnUiThread {
                    billingClient.launchBillingFlow(activity, flowParams)
                }
            } else {
                showFallbackDialog(activity)
            }
        }
    }

    private fun showFallbackDialog(activity: Activity) {
        val isDebuggable = (
            activity.applicationInfo.flags and
                ApplicationInfo.FLAG_DEBUGGABLE
            ) != 0

        activity.runOnUiThread {
            if (activity.isFinishing || activity.isDestroyed) return@runOnUiThread
            val builder = AlertDialog.Builder(activity)
                .setTitle("Upgrade to Pro")
            if (isDebuggable) {
                builder.setMessage(
                    "Google Play Billing is unavailable or " +
                        "'pro_unlock' is not configured yet.\n\n" +
                        "Unlock Pro features for debug testing?"
                )
                builder.setPositiveButton("Unlock (Debug)") { _, _ ->
                    setProUnlocked(true)
                    Toast.makeText(
                        activity,
                        "Pro unlocked for debug testing",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
                builder.setNegativeButton("Cancel", null)
            } else {
                builder.setMessage(
                    "One-time Pro unlock (pro_unlock) via Google " +
                        "Play is currently unavailable. Please check " +
                        "your Google Play connection and try again."
                )
                builder.setPositiveButton("OK", null)
            }
            builder.show()
        }
    }
}
