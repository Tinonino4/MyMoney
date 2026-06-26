# ADR 002: Investment Module Architecture

## Status
Accepted

## Context
We need to track investments in the system. The options were to create a transactional share-based ledger (where every individual purchase/sale of shares is tracked with its price and quantity) or a simplified portfolio approach.

## Decision
We decided to adopt a simplified portfolio approach optimized for Boglehead/Hold strategies. The domain model tracks:
- `investedAmount`: The total principal invested.
- `currentValue`: The current value of the investment, updated manually or via API integrations.

When funds are withdrawn, the `investedAmount` is reduced proportionally to the withdrawal ratio (withdrawal amount / current value) to accurately reflect the return on the remaining invested amount.

## Consequences
- **Positive**: Simpler data model and API. Easier for users who just want to track overall portfolio performance without logging every individual trade.
- **Negative**: Less granular history. Cannot easily calculate capital gains on specific share lots for tax purposes.
