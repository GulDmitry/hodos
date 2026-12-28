# hodos-51-dense-search: dense search ranks beside BM25 only when an embedding model is configured

## Why

Embeddings were left out on thin evidence; the seam lets the bench's hybrid arm overturn that without a redesign.

## What Changes

- Vectors are kept per node beside the model's name and the hash of the text they embed; a changed text recomputes its
  vector alone.
- With vectors, search fuses its BM25 ranking with a cosine ranking by reciprocal rank; without, it is BM25 alone.
- The bench gains the arm `hybrid`, refused when no embedding model is configured.

## Impact

`index` spec: one requirement modified. The index file is unchanged.
