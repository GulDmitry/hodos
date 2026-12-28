# Order states

| Entity | State | Kind |
|--------|-------|------|
| order | open | initial |
| order | paid | |
| order | closed | terminal |

# Order transitions

| Transition | Entity | From | To |
|------------|--------|------|----|
| pay | order | open | paid |
| close | order | paid | closed |
