# Wallet Topup Service - Temporal Workflow Demo

## 1. What This Demo Is

This Spring Boot application demonstrates how to use **Temporal** to orchestrate a distributed financial transaction across two disparate systems. The scenario is a wallet topup operation that requires:

1. **Revenue recognition in Salesforce** - Recording the financial transaction for accounting/billing
2. **Wallet balance update via a WalletProvider** - Actually crediting the customer's wallet

Both operations must succeed atomically, or neither should persist. If the WalletProvider registration fails after Salesforce has already recorded the revenue, the Salesforce transaction must be compensated (rolled back).

The demo exposes a REST API endpoint (`POST /api/v1/wallets/{walletId}/topup`) that triggers a Temporal workflow to orchestrate these two operations with automatic retry logic, compensation (rollback) on failure, and durability guarantees.

## 2. The Hard Part: Distributed Transactions

### The Challenge

In distributed systems, ensuring atomicity across multiple independent services is notoriously difficult. Traditional ACID transactions work within a single database, but when operations span multiple services (each with their own database), you face several fundamental problems:

- **Network unreliability**: Requests can fail, timeout, or arrive out of order
- **Partial failures**: One service succeeds while another fails
- **Inconsistent state**: Without coordination, systems can end up in conflicting states
- **No rollback mechanism**: Unlike database transactions, there's no built-in way to "undo" a completed remote operation

### Theoretical Foundations

**CAP Theorem**: States that a distributed system can only guarantee two of three properties: Consistency, Availability, and Partition tolerance. In practice, network partitions will happen, so you must choose between consistency and availability.

**PACELC Theorem**: Extends CAP by adding that even when the system is running normally (no partition), there's a tradeoff between Latency and Consistency. In a partition, choose between Availability and Consistency; Else (no partition), choose between Latency and Consistency.

**Two Generals Problem**: A classic thought experiment demonstrating that it's impossible to guarantee perfect agreement between two parties communicating over an unreliable channel. This illustrates why achieving perfect consistency in distributed systems is fundamentally impossible without making tradeoffs.

### Common Approaches

1. **Two-Phase Commit (2PC)**: Requires all services to agree before committing, but creates blocking points and is fragile under network failures
2. **Saga Pattern**: Breaks a distributed transaction into local transactions with compensating actions if something fails
3. **Event Sourcing**: Records all state changes as events, enabling replay and eventual consistency
4. **Orchestration**: A central coordinator (like Temporal) manages the workflow state and execution

## 3. What is Temporal?

**Temporal** is a workflow orchestration engine that solves distributed system challenges by providing:

- **Durable Execution**: Workflow state is persisted automatically, surviving crashes and restarts
- **Automatic Retries**: Activities can be configured to retry on failure with exponential backoff
- **Saga Pattern Support**: Built-in compensation logic for rolling back completed steps
- **Visibility**: Complete audit trail of workflow execution history
- **Deterministic Replay**: Failed workflows can be resumed from their last checkpoint

Temporal works by:
1. Persisting workflow state to a database after every step
2. Using workers to execute activities (actual business logic)
3. Coordinating activity execution based on workflow definitions
4. Replaying workflows from history when needed (after failures, during debugging, etc.)

This provides "workflow as code" where complex distributed logic can be written as simple procedural code, and Temporal handles all the reliability and state management concerns.

## 4. This Codebase


### Key Components

**Controller Layer** (`WalletController.kt:33`):
- REST endpoint that accepts topup requests
- Creates a Temporal workflow stub and executes it synchronously
- Returns success/failure response with transaction IDs

**Workflow Layer** (`WalletTopupWorkflowImpl.kt:34`):
- Defines the orchestration logic using Temporal's Saga pattern
- Step 1: Registers compensation action for Salesforce transaction
- Step 2: Creates revenue transaction in Salesforce
- Step 3: Registers topup with WalletProvider
- On failure: Automatically triggers compensation to cancel Salesforce transaction

**Activity Layer** (`WalletTopupActivitiesImpl.kt:19`):
- `recogniseRevenueInSalesforce`: Creates financial transaction in Salesforce
- `registerTopupWithProvider`: Credits the wallet via WalletProvider API
- `cancelRevenueRecognition`: Compensation action to rollback Salesforce transaction

**Client Abstractions**:
- `SalesforceClient` interface: Defines operations for Salesforce integration
- `WalletProviderClient` interface: Defines operations for wallet provider integration
- Stub implementations available for testing without real external services

### Reliability Features

1. **Retry Logic** (`WalletTopupWorkflowImpl.kt:17`):
   - Maximum 2 attempts per activity
   - Exponential backoff (1s initial, 5s maximum)
   - 20s activity timeout

2. **Saga Compensation** (`WalletTopupWorkflowImpl.kt:37`):
   - Parallel compensation for faster rollback
   - Automatic triggering on workflow failure
   - Detached cancellation scope to ensure compensation completes

3. **Idempotency**:
   - Request IDs ensure operations can be safely retried
   - WalletProvider uses idempotency tokens to prevent duplicate topups

### Running the Demo

1. Start Temporal server (requires Docker):
   ```bash
   docker compose up -d
   ```

2. Run the Spring Boot tests:
   ```bash
   ./gradlew test
   ```

3. View workflow execution in Temporal Web UI:
   ```
   http://localhost:8080
   ```

### Further Reading

- [CAP Theorem](https://en.wikipedia.org/wiki/CAP_theorem)
- [PACELC Theorem](https://en.wikipedia.org/wiki/PACELC_theorem)
- [Two Generals Problem](https://en.wikipedia.org/wiki/Two_Generals%27_Problem)
- [Temporal Documentation](https://docs.temporal.io/)
- [Saga Pattern](https://microservices.io/patterns/data/saga.html)