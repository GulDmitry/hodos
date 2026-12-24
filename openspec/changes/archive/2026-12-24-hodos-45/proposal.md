# hodos-45: a hosted vendor's model answers nav through its own driver

## Why

A measurement needs one strong hosted model as its upper bound beside the local ones.

## What Changes

- A driver in `adapter` for the Anthropic Messages API, never marked local.
- The model is chosen by the key `model` of the configuration; an unset key variable, a missing key or a private corpus sent to
  a driver not marked local stops `hodos nav` before any model is called.

## Impact

`nav` spec: two requirements modified.
