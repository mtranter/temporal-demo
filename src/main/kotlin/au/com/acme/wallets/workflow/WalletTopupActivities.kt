package au.com.acme.wallets.workflow

import io.temporal.activity.ActivityInterface
import io.temporal.activity.ActivityMethod
import java.util.UUID

@ActivityInterface
interface WalletTopupActivities {

    @ActivityMethod
    fun recogniseRevenueInSalesforce(requestId: UUID, transactionIdentifier: String, walletId: String, amount: Double): String

    @ActivityMethod
    fun registerTopupWithProvider(
        requestId: UUID,
        walletId: String,
        amount: Double,
        idempotencyToken: String
    ): String

    @ActivityMethod
    fun cancelRevenueRecognition(createTransactionRequestId: UUID, transactionIdentifier: String): Boolean
}