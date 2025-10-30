package au.com.acme.wallets.workflow

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import io.temporal.workflow.WorkflowInterface
import io.temporal.workflow.WorkflowMethod

data class WalletTopupInput @JsonCreator constructor(
    @JsonProperty("walletId") val walletId: String,
    @JsonProperty("amount") val amount: Double,
    @JsonProperty("idempotencyToken") val idempotencyToken: String
)

data class WalletTopupResult @JsonCreator constructor(
    @JsonProperty("success") val success: Boolean,
    @JsonProperty("transactionId") val transactionId: String?,
    @JsonProperty("walletProviderTransactionId") val walletProviderTransactionId: String?,
    @JsonProperty("message") val message: String
)

@WorkflowInterface
interface WalletTopupWorkflow {
    @WorkflowMethod
    fun topupWallet(input: WalletTopupInput): WalletTopupResult
}