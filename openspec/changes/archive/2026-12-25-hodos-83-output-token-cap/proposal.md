# hodos-83-output-token-cap: every model call asks for at most 4096 output tokens

## Why

The local llama-server answered no `nav` run: with no output cap in the request, a 9B model wrote until its 16K slot
overflowed, and every run ended as a model failure. The hosted driver already sent a cap; the local one sent none.

## What Changes

- Both drivers ask for at most 4096 output tokens per call, one constant in `ModelEndpoint`.

## Impact

`nav` spec: one requirement added. `adapter`: `ChatJson`, `MessagesJson`, `ModelEndpoint`.
