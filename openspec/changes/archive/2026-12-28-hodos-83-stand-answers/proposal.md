# hodos-83-stand-answers: a model answer is kept by its input

## Why

A stand run that is cut, resumed or repeated called the model again for every conversation it had already asked, and
spent its tokens and its ceiling twice.

## What Changes

- The key `model.answers` names a folder; the model's turns are kept there under the hash of its name and conversation.
- A kept turn costs no call and no spend; it returns the tokens it was made with.
- A report names the calls made and the calls kept.

## Impact

`nav` spec: two requirements added.
