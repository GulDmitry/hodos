# CI

A local `./gradlew gate` green predicts a CI green. A CI red after a local green is a divergence defect: it gets a row
below and its fix in the local run, never a rerun. A row names the cause and the step that now catches it locally.
Where no local step can, the row says why and what covers it instead.

| CI step | runs locally | why it can differ | covered by |
|---------|--------------|-------------------|------------|
| `native` | `:cli:nativeCompile :cli:nativeSmokeTest`, outside `gate`, with `GRAALVM_HOME` | `gate` builds no binary | the `native` job of `ci.yml` |
| `mutation` gate | `gate` runs `pitestDiff`; CI's `gate` job passes `-PnoMutation` | a release request mutates the whole diff against `main`, past the per-module hang guard | the non-required `mutation` job of `ci.yml` |
| `mutation` base | `pitestDiff` judges against `origin/main`, as CI, unless `-PpitestBase` | a laptop judged against `HEAD`, so a committed change went unmutated | `pitestDiff`'s default base, and `checkFixTrailers` on the same commits |
| OpenSpec and agnix | `checkToolVersions` in `gate` | a global install of another release than `.github/npm` locks | `checkToolVersions` |
| `dependency review` | none | it reads live advisory data of GitHub | the nightly `scan` job reads the locks |
