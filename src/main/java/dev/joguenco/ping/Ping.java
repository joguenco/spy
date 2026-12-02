package dev.joguenco.ping;

public record Ping(String message) {
    public Ping {
        message = "pong";
    }
}
