## ADDED Requirements

### Requirement: A tree of several stores is indexed a store at a time
The key `index` SHALL take a page, a glob or a list, each match a store's index, which lists the capabilities its folder
holds (`IndexGate`) and is a depth-0 page for navigability (`NavigabilityGate`). With two stores or more, each SHALL
compile its own flat index under its cap, headed by its store (`FlatIndex`), and `route` SHALL rank stores first, a line
naming its store (`Routes`). A tree of one store SHALL answer as before.
#### Scenario: Two stores
- **WHEN** a requirement lies under `business/ordering` and one under `infrastructure/shop`
- **THEN** the flat index holds two parts headed `# business/ordering` and `# infrastructure/shop`, each under its cap
#### Scenario: A route over two stores
- **WHEN** `route items` matches a capability of each store
- **THEN** each line ends `search in` its store
#### Scenario: A capability of another store's index
- **WHEN** `index` is `business/*/index.md` and only `business/a/index.md` links `business/a/cart/spec.md`
- **THEN** `cart` is reported by neither index
#### Scenario: A requirement under its store's index
- **WHEN** a requirement's page is linked from its store's index
- **THEN** navigability counts it one link deep
