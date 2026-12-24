# checkout Specification

## Purpose
Holds the checkout.

## Requirements

### Requirement: A failed payment is shown
The page SHALL show `payment-failed` when the bank declines.
#### Scenario: A declined card
- **WHEN** the bank declines the card
- **THEN** the buyer reads why
