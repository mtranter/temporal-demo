package au.com.acme.wallets.workflow

import io.temporal.activity.ActivityOptions
import io.temporal.common.RetryOptions
import io.temporal.spring.boot.WorkflowImpl
import io.temporal.workflow.Saga
import io.temporal.workflow.Workflow
import org.slf4j.LoggerFactory
import java.time.Duration


@WorkflowImpl(taskQueues = ["wallet-topup-queue"])
class WalletTopupWorkflowImpl : WalletTopupWorkflow {

    private val logger = LoggerFactory.getLogger(WalletTopupWorkflowImpl::class.java)

    private val activityOptions = ActivityOptions.newBuilder()
        .setStartToCloseTimeout(Duration.ofSeconds(20))
        .setScheduleToCloseTimeout(Duration.ofMinutes(5))
        .setRetryOptions(
            RetryOptions.newBuilder()
                .setInitialInterval(Duration.ofSeconds(1))
                .setMaximumInterval(Duration.ofSeconds(5))
                .setMaximumAttempts(2)
                .build()
        )
        .build()

    private val activities = Workflow.newActivityStub(
        WalletTopupActivities::class.java,
        activityOptions
    )

    override fun topupWallet(input: WalletTopupInput): WalletTopupResult {
        logger.info("Starting wallet topup workflow for wallet: ${input.walletId}, amount: ${input.amount}")

        val sagaOptions = Saga.Options.Builder().setParallelCompensation(true).build()
        val saga = Saga(sagaOptions)
        return try {
            // Step 1: Create Transaction in Salesforce
            val transactionIdentifier = "wallet-topup-transaction-${input.walletId}-${Workflow.randomUUID()}"
            val createTransactionRequestId = Workflow.randomUUID()

            saga.addCompensation { activities.cancelRevenueRecognition(createTransactionRequestId, transactionIdentifier) }
            val transactionId =
                activities.recogniseRevenueInSalesforce(createTransactionRequestId, transactionIdentifier, input.walletId, input.amount)

            val walletProviderTransactionId = activities.registerTopupWithProvider(
                createTransactionRequestId,
                input.walletId,
                input.amount,
                input.idempotencyToken
            )

            logger.info("WalletProvider registration complete, transaction ID: $walletProviderTransactionId")

            WalletTopupResult(
                success = true,
                transactionId = transactionId,
                walletProviderTransactionId = walletProviderTransactionId,
                message = "Wallet topup successful"
            )
        } catch (e: Exception) {
            logger.error("Wallet topup workflow failed for wallet: ${input.walletId}", e)
            Workflow.newDetachedCancellationScope(Runnable { saga.compensate() }).run()

            WalletTopupResult(
                success = false,
                transactionId = null,
                walletProviderTransactionId = null,
                message = "Wallet topup failed: ${e.message}"
            )
        }
    }
}
