package au.com.acme.wallets.client

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * Stub implementation of SalesforceClient for development/testing.
 * Replace with actual implementation when integrating with Salesforce API.
 */
@Component
class StubSalesforceClient : SalesforceClient {

    private val logger = LoggerFactory.getLogger(StubSalesforceClient::class.java)

    override fun registerRevenue(
        requestId: UUID,
        identifier: String,
        walletId: String,
        budget: Double
    ): String {
        logger.info("Stub: Creating transaction for wallet $walletId with budget $budget")
        Thread.sleep(100) // Simulate API call
        val id = "TX-${identifier}"
        logger.info("Stub: Transaction created successfully: $identifier")
        return id
    }

    override fun cancelTransaction(requestId: UUID, transactionIdentifier: String): Boolean {
        logger.info("Stub: Cancelling transaction $transactionIdentifier")
        Thread.sleep(100) // Simulate API call
        logger.info("Stub: Transaction cancelled successfully")
        return true
    }
}