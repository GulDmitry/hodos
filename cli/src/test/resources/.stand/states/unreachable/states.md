# Order states

| Entity | State | Kind |
|--------|-------|------|
| order | open | initial |
| order | paid | |
| order | lost | |
| order | closed | terminal |

# Order transitions

| Transition | Entity | From | To |
|------------|--------|------|----|
| pay | order | open | paid |
| find | order | lost | closed |
| close | order | paid | closed |
