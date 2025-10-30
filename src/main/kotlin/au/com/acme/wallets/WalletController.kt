package au.com.acme.wallets

import au.com.acme.wallets.workflow.WalletTopupInput
import au.com.acme.wallets.workflow.WalletTopupWorkflow
import io.temporal.client.WorkflowClient
import io.temporal.client.WorkflowOptions
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

data class WalletTopupRequest(
    val amount: Double,
    val idempotencyKey: String,
)

data class WalletTopupResponse(
    val workflowId: String,
    val success: Boolean,
    val transactionId: String?,
    val walletProviderTransactionId: String?,
    val message: String
)

@RestController
@RequestMapping("/api/v1/wallets")
class WalletController(
    private val workflowClient: WorkflowClient
) {
    private val logger = LoggerFactory.getLogger(WalletController::class.java)

    @PostMapping("/{walletId}/topup")
    fun topupWallet(@PathVariable walletId: UUID, @RequestBody request: WalletTopupRequest): ResponseEntity<WalletTopupResponse> {
        logger.info("Received wallet topup request for wallet: ${walletId}, amount: ${request.amount}")

        // Generate unique IDs
        val workflowId = "wallet-topup-${walletId}-${UUID.randomUUID()}"
        val idempotencyToken = UUID.randomUUID().toString()

        // Configure workflow options
        val options = WorkflowOptions.newBuilder()
            .setWorkflowId(workflowId)
            .setTaskQueue("wallet-topup-queue")
            .build()

        // Create workflow stub
        val workflow = workflowClient.newWorkflowStub(WalletTopupWorkflow::class.java, options)

        // Execute workflow synchronously (blocking)
        // For async execution, use WorkflowClient.start() instead
        val result = workflow.topupWallet(
            WalletTopupInput(
                walletId = walletId.toString(),
                amount = request.amount,
                idempotencyToken = idempotencyToken
            )
        )

        logger.info("Workflow completed for wallet: ${walletId}, success: ${result.success}")

        val response = WalletTopupResponse(
            workflowId = workflowId,
            success = result.success,
            transactionId = result.transactionId,
            walletProviderTransactionId = result.walletProviderTransactionId,
            message = result.message
        )

        return if (result.success) {
            ResponseEntity.ok(response)
        } else {
            ResponseEntity.status(500).body(response)
        }
    }
}