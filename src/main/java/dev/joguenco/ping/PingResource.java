package dev.joguenco.ping;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;

@Path("/ping")
public class PingResource {

    @GET
    @Produces("application/json")
    public Ping ping() {
        return new Ping("pong");
    }
}
