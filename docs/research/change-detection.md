# Change detection

What peers check about a change between spec and code, and the gates hodos builds on it: markers, cycles, cited
commands, ids named in code, a semantic diff, review stamps, drift and SARIF. Pages read 2026-12-24 unless said.

## Markers

- Spec Kit's analyze command, pass B, flags "`TODO`, TKTK, `???`, `<placeholder>`, etc." as unresolved
  ([analyze.md](https://github.com/github/spec-kit/blob/main/templates/commands/analyze.md)). Confirmed.
- planlint's rule S001 names `[NEEDS CLARIFICATION]` only ([planlint](https://github.com/ianshank/planlint)). Confirmed.
- hodos's default list: `TBD`, `TBC`, `TODO`, `???`, `[NEEDS CLARIFICATION`, a whole token of prose outside code; the
  list is profile data. `TKTK` is left out: no OpenSpec tree read uses it (unmeasured).

## Cycles

- Doorstop validates that no item links form a cycle
  ([item reference](https://github.com/doorstop-dev/doorstop/blob/develop/docs/reference/item.md)). The exact rule is
  not on the page (unverified).
- hodos reads every edge kind but `links` and `mentions`, whose loops are back links, one kind per cycle.

## Smells

- Smella reports requirement smells (vague words, escape clauses, open-ended lists) at a precision of 59 %, summarised
  in [peer-features](peer-features.md). Too low to gate; an advisory lint was kept only if its `Vague` ablation showed
  a cost. On Claude Haiku it showed none
  ([measured](../measurements/nav.md#2026-12-25-the-vague-word-ablation-on-claude-haiku)), so hodos ships no smells check.

## Cited commands

- planlint G004 checks that every cited `make <target>` exists, from text only: "it never shells out to make"
  ([planlint](https://github.com/ianshank/planlint)). Confirmed.
- hodos reads Makefile rules, Gradle task registrations and `package.json` scripts as text; a task a plugin brings is a
  configured row with its reason. Recall over scripts registering a task through a variable is unmeasured.

## Stamps and fingerprints

- Doorstop's fingerprint is SHA-256, URL-safe Base64, over the UID, text, ref and link UIDs; a link stores its
  parent's fingerprint at review ([item reference](https://github.com/doorstop-dev/doorstop/blob/develop/docs/reference/item.md)).
  The suspect rule and the hashed serialisation are not on the page (unverified).
- hodos hashes a node's text with white space collapsed, so a rewrap keeps the fingerprint; a stamp keeps the
  fingerprint of the link's specification end.

## Drift

- spec-drift, SpecSync and SpecGov report a requirement and its code moving apart, summarised in
  [peer-features](peer-features.md); none states a precision (unverified).
- hodos compares a requirement's fingerprint with the declarations of the code symbols it names. A whole declaration
  changes on any edit of its type, so most findings name a type changed for another requirement: precision measured in
  [measurements](../measurements/check.md#2026-12-25-drift-precision-over-one-change), drift stays advisory.

## SARIF

- SARIF 2.1.0 with Errata 01 is an OASIS Standard of 2023-08-28; a relative `uri` goes with a `uriBaseId`
  ([OASIS](https://docs.oasis-open.org/sarif/sarif/v2.1.0/sarif-v2.1.0.html)). Confirmed. The errata 01 schema is
  draft-04 and `result` requires only `message`: settled by hodos's schema test.
- The code host's SARIF page reads `message.text`, one location with a repository-relative `uri` and
  `region.startLine`, and of `partialFingerprints` only `primaryLocationLineHash`, filled by its upload action when
  absent ([SARIF support](https://docs.github.com/en/code-security/code-scanning/integrating-with-code-scanning/sarif-support-for-code-scanning)).
  Confirmed. Whether another `$schema` URL is refused: unverified.
