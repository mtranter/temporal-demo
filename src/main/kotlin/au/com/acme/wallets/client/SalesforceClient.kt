package au.com.acme.wallets.client

import java.util.UUID

/**
 * Client interface for interacting with Salesforce API.
 * Used to create and cancel transaction for wallet topups.
 */
interface SalesforceClient {

    /**
     * Creates a new transaction in Salesforce with the specified budget.
     *
     * @param requestId Unique identifier for this request (for idempotency)
     * @param identifier Business identifier for the transaction
     * @param walletId The wallet ID this transaction is associated with
     * @param budget The transaction budget amount
     * @return The Salesforce transaction ID
     * @throws SalesforceClientException if transaction creation fails
     */
    fun registerRevenue(
        requestId: UUID,
        identifier: String,
        walletId: String,
        budget: Double
    ): String

    /**
     * Cancels an existing transaction in Salesforce.
     *
     * @param requestId The original request ID used to create the transaction
     * @param transactionIdentifier The business identifier of the transaction to cancel
     * @return true if cancellation was successful
     * @throws SalesforceClientException if transaction cancellation fails
     */
    fun cancelTransaction(requestId: UUID, transactionIdentifier: String): Boolean
}

/**
 * Exception thrown when Salesforce API operations fail.
 */
class SalesforceClientException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)