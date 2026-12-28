## MODIFIED Requirements

### Requirement: A deep path to content is advised to be flattened
Every `navigability` depth finding SHALL count towards one `flatten-index` per entry page (`FlattenIndexRecommender`). It
names the configured `index` as the entry page and the requirements the findings name; where `index` names several
store indexes, the entry page is the index of the requirement's own store.
#### Scenario: Three hops to a requirement
- **WHEN** the `navigability` gate finds a requirement three links from the entry page
- **THEN** the recommendation names the entry page and the requirement and clears that finding
#### Scenario: A requirement under one of two store indexes
- **WHEN** `index` is `business/*/index.md` and a requirement of `business/a` lies three links deep
- **THEN** the recommendation names `business/a/index.md` and the requirement

## ADDED Requirements

### Requirement: A fact page past its budget is advised to split by aggregate
A `size` finding on a page whose fact rows name two aggregates or more SHALL get a `split-by-aggregate` naming the
page and each aggregate with its fact count, the largest first (`SplitByAggregateRecommender`). It is unmeasured.
#### Scenario: A page of two aggregates
- **WHEN** `business/ordering/cart/facts.md` passes its budget and lists two facts of `Order` and one of `Invoice`
- **THEN** the recommendation is to split it by aggregate: `Order` (2 facts), `Invoice` (1 facts)

### Requirement: A capability's unspecified facts are advised to be specified
A capability whose fact page lists facts no requirement of its folder specifies SHALL get an `intent-coverage` naming
its spec, its fact page and the count of such facts of all (`IntentCoverageRecommender`). It is unmeasured.
#### Scenario: One fact of two unspecified
- **WHEN** a capability's fact page lists two operations and one requirement specifies one
- **THEN** the recommendation asks for requirements specifying the 1 of 2 facts

### Requirement: A deployment term in a business requirement is advised to move
A `layers` finding SHALL get a `move-between-layers` naming the sentence and the infrastructure store of the system
whose container the named instance runs (`MoveBetweenLayersRecommender`). It is unmeasured.
#### Scenario: A host in a business requirement
- **WHEN** a business requirement names the host `host1` and an instance on `host1` runs `Shop/Api`
- **THEN** the recommendation is to move the sentence to the store `infrastructure/shop`
