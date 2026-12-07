package dev.joguenco.version;

public record Application(
        String name,
        String author,
        String versionOS,
        String versionRuntime,
        String versionDatabase,
        String version) {}
