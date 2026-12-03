# Banking Transaction Service

The transaction service records simulated payment attempts and retrieves payment history for the banking demo. It uses Spring WebFlux and Spring Data R2DBC to store records in SQL Server. The gateway and user service refer to it as `payment-service`.

## API

The service listens on port `8083` by default. Through the gateway, add the `/transaction` prefix and send a bearer token.

| Method and service path | Purpose | JSON input |
| --- | --- | --- |
| `POST /` | Record a payment attempt and return its transaction ID and status | `userId`, `amount` |
| `POST /by-users` | Retrieve payment history grouped by user ID | `userIds` array |

The service assigns a transaction ID and marks positive amounts `SUCCESS` and missing or non-positive amounts `FAIL`. This status describes the simulated payment attempt; the surrounding `ApiResponse<T>` describes the API operation. The service does not check balances, move funds, or connect to a payment processor.

## Build and run

Use **JDK 21**, Maven, and **Spring Boot 4.0.5**. Follow the [local dependency build order](../banking-common-utils/docs/webflux-feature-rollout.md#local-build) for sibling checkouts.

Configure `spring.r2dbc` in [application.yml](src/main/resources/application.yml) or a profile override. Local defaults target SQL Server at `localhost:1433`, database `maybank_demo_db`. A live payment flow requires the `payments` table.

```sh
mvn package
java -jar target/banking-transaction-service-0.0.1-SNAPSHOT.jar
```

The repository includes a Spring application-context smoke test. It does not verify payment persistence against a live database.
