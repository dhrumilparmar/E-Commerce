# Spec Delta

## ADDED Requirements

### Requirement: Stock Reservation Reversion and Restocking
The system SHALL provide a stock reversion endpoint or listener that accepts order cancellation or payment failure notifications with product SKUs and quantities, adding the reverted quantities back to the available inventory.

#### Scenario: Successful stock reversion increases available quantity
- **WHEN** a stock reversion request is received for valid SKUs and quantities due to order cancellation or payment failure
- **THEN** the system adds the reverted quantities back to the available_quantity of the corresponding SKUs and returns success

#### Scenario: Stock reversion creates audit log entry
- **WHEN** stock reservation reversion is processed for product SKUs
- **THEN** the system creates an audit log entry documenting the reversion action and quantities
