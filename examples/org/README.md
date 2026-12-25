# Acme Shop organization

A synthetic organization: two systems, four containers and three repositories, every name invented.
`hodos org generate` reads the architecture model and the mounted repositories and writes the stores under
`organization/`; `./gradlew :cli:orgExample` fails when a rebuild differs from them.

| capability | Purpose |
|------------|---------|
| [checkout](organization/business/checkout/checkout/spec.md) | The purpose is not written yet: a person writes it. |
| [invoice](organization/business/billing/invoice/spec.md) | The purpose is not written yet: a person writes it. |
| [billing-containers](organization/infrastructure/billing/billing-containers/spec.md) | The purpose is not written yet: a person writes it. |
| [shop-containers](organization/infrastructure/shop/shop-containers/spec.md) | The purpose is not written yet: a person writes it. |

Hand-written pages beside the generated ones:

- [checkout drafts](organization/business/checkout/checkout/draft.md#requirement-place-an-order): the order requirement, and one draft not yet accepted
- [invoice drafts](organization/business/billing/invoice/draft.md#requirement-place-an-order): the same order requirement, written twice on purpose
