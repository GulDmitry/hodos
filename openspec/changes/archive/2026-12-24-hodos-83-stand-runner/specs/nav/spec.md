## ADDED Requirements

### Requirement: A bench runs the cases and models it is given
`hodos nav bench --cases` SHALL run only the cases of those ids. Each `--model` folder SHALL run the bench once, the `model`
and `nav.price` of its `hodos.yml` in place of the first tree's, its transcripts and log under the folder's name
(`NavBenchCommand`).
#### Scenario: Chosen cases
- **WHEN** `hodos nav bench` is given `--cases` naming one of two cases, or an id no case has
- **THEN** the log holds the runs of that case alone, or the bench exits 2 naming the id
#### Scenario: Two models
- **WHEN** `hodos nav bench` is given two `--model` folders
- **THEN** each folder's model runs every case, its transcripts and log apart under the folder's name
