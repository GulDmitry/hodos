package dev.hodos.loop.fake;

import dev.hodos.loop.port.Repo;

public record FakeRepo(String head, String branch) implements Repo {}
