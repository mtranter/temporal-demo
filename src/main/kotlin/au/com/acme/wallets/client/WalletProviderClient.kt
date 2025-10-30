package au.com.acme.wallets.client

import java.util.UUID

/**
 * Client interface for interacting with WalletProvider API.
 * Used to register wallet topups with WalletProvider system.
 */
interface WalletProviderClient {

    /**
     * Registers a wallet topup with WalletProvider.
     *
     * @param requestId Unique identifier for this request
     * @param walletId The wallet ID being topped up
     * @param amount The topup amount
     * @param idempotencyToken Token to ensure idempotent operations (prevents duplicate topups on retry)
     * @return The WalletProvider transaction ID
     * @throws WalletProviderException if topup registration fails
     */
    fun registerTopup(
        requestId: UUID,
        walletId: String,
        amount: Double,
        idempotencyToken: String
    ): String
}

/**
 * Exception thrown when WalletProvider API operations fail.
 */
class WalletProviderException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)