package dev.hodos.adapter.config;

import com.fasterxml.jackson.annotation.JsonProperty;

record CorpusKey(@JsonProperty("private") boolean privateCorpus) {}
