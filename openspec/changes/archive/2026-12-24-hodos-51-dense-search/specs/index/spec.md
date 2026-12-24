## MODIFIED Requirements

### Requirement: Dense search is a seam that is off by default
Search SHALL call an embedding model only when the key `embedding` names one (`Embedder`, `EmbeddingModel`). It
SHALL keep each node's vector beside the model's name and its text's hash (`Vectors`, `VectorsFile`), and fuse BM25
with the cosine ranking of the `caps.dense-nodes` nearest nodes by reciprocal rank, constant 60 (`Dense`, `Hybrid`,
both unmeasured). The bench's arm `hybrid` alone SHALL search so (`ArmTools`).
#### Scenario: No model configured
- **WHEN** the configuration names no embedding model
- **THEN** `hodos index` and `hodos search` call no model and no host
#### Scenario: A source changed
- **WHEN** one node's text changes and the vectors are refreshed
- **THEN** only its vector is recomputed
#### Scenario: Vectors of different lengths
- **WHEN** the query's vector and a node's differ in length
- **THEN** search is refused naming both lengths
