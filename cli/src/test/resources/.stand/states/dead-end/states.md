# Order states

| Entity | State | Kind |
|--------|-------|------|
| order | open | initial |
| order | paid | |
| order | shipped | |
| order | closed | terminal |

# Order transitions

| Transition | Entity | From | To |
|------------|--------|------|----|
| pay | order | open | paid |
| ship | order | paid | shipped |
| close | order | paid | closed |
