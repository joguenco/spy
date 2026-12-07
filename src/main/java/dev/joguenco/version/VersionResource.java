package dev.joguenco.version;

import io.quarkus.arc.profile.UnlessBuildProfile;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@UnlessBuildProfile("prod")
@Path("/version")
public class VersionResource {

    @ConfigProperty(name = "quarkus.application.version")
    String version;

    @Inject EntityManager entityManager;

    @GET
    @Produces("application/json")
    public Application getVersion() {
        var versionOS =
                """
                %s %s %s\
                """
                        .formatted(
                                System.getProperty("os.name"),
                                System.getProperty("os.version"),
                                System.getProperty("os.arch"));
        String databaseVersion =
                entityManager.createNativeQuery("select version()", String.class).getSingleResult();

        return new Application(
                "Spy",
                "Jorge Luis",
                versionOS,
                "Java " + System.getProperty("java.runtime.version"),
                databaseVersion,
                version);
    }
}
