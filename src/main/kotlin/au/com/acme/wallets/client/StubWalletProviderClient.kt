package au.com.acme.wallets.client

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * Stub implementation of WalletProviderClient for development/testing.
 * Replace with actual implementation when integrating with WalletProvider API.
 */
@Component
class StubWalletProviderClient : WalletProviderClient {

    private val logger = LoggerFactory.getLogger(StubWalletProviderClient::class.java)

    override fun registerTopup(
        requestId: UUID,
        walletId: String,
        amount: Double,
        idempotencyToken: String
    ): String {
        logger.info("Stub: Registering topup for wallet $walletId, amount $amount with idempotency token $idempotencyToken")
        Thread.sleep(100) // Simulate API call
        val transactionId = "WalletProvider-${UUID.randomUUID()}"
        logger.info("Stub: Topup registered successfully: $transactionId")
        return transactionId
    }
}