package au.com.acme.wallets.workflow

import au.com.acme.wallets.client.SalesforceClient
import au.com.acme.wallets.client.WalletProviderClient
import io.temporal.spring.boot.ActivityImpl
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.util.UUID

@Component
@ActivityImpl(workers = ["wallet-topup-worker"])
class WalletTopupActivitiesImpl(
    private val salesforceClient: SalesforceClient,
    private val walletProviderClient: WalletProviderClient
) : WalletTopupActivities {

    private val logger = LoggerFactory.getLogger(WalletTopupActivitiesImpl::class.java)

    override fun recogniseRevenueInSalesforce(
        requestId: UUID,
        transactionIdentifier: String,
        walletId: String,
        amount: Double
    ): String {
        logger.info("Creating transaction for wallet: $walletId with budget: $amount, requestId: $requestId, identifier: $transactionIdentifier")

        return try {
            val transactionId = salesforceClient.registerRevenue(requestId, transactionIdentifier, walletId, amount)
            logger.info("Transaction created successfully: $transactionId with identifier: $transactionIdentifier")
            transactionId
        } catch (e: Exception) {
            logger.error("Failed to create transaction for wallet: $walletId", e)
            throw RuntimeException("Transaction creation failed: ${e.message}", e)
        }
    }

    override fun registerTopupWithProvider(
        requestId: UUID,
        walletId: String,
        amount: Double,
        idempotencyToken: String
    ): String {
        logger.info("Registering topup with WalletProvider for wallet: $walletId, amount: $amount, idempotency token: $idempotencyToken")

        return try {
            val transactionId = walletProviderClient.registerTopup(requestId, walletId, amount, idempotencyToken)
            logger.info("WalletProvider topup registered successfully: $transactionId")
            transactionId
        } catch (e: Exception) {
            logger.error("Failed to register topup with WalletProvider for wallet: $walletId", e)
            throw RuntimeException("WalletProvider registration failed: ${e.message}", e)
        }
    }

    override fun cancelRevenueRecognition(createTransactionRequestId: UUID, transactionIdentifier: String): Boolean {
        logger.info("Cancelling transaction with identifier: $transactionIdentifier, requestId: $createTransactionRequestId")

        return try {
            val result = salesforceClient.cancelTransaction(createTransactionRequestId, transactionIdentifier)
            logger.info("Transaction cancelled successfully: $transactionIdentifier")
            result
        } catch (e: Exception) {
            logger.error("Failed to cancel transaction: $transactionIdentifier", e)
            throw RuntimeException("Transaction cancellation failed: ${e.message}", e)
        }
    }
}