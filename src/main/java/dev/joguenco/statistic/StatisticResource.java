package dev.joguenco.statistic;

import dev.joguenco.statistic.dto.DetailRequest;
import dev.joguenco.statistic.dto.StatisticRequest;
import dev.joguenco.statistic.model.Detail;
import dev.joguenco.statistic.model.Statistic;
import io.quarkus.hibernate.orm.rest.data.panache.PanacheEntityResource;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import io.quarkus.panache.common.Sort.Direction;
import io.quarkus.rest.data.panache.MethodProperties;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import org.hibernate.Hibernate;

public interface StatisticResource extends PanacheEntityResource<Statistic, Long> {

    /*
     * Disable all REST Data Panache generated endpoints.
     * Only the custom methods declared below are exposed.
     */

    /** Replaces the generated list and the previous unbounded findAll. */
    @MethodProperties(exposed = false)
    default List<Statistic> list(Page page, Sort sort) {
        Page requestedPage = page != null ? page : Page.of(0, 20);
        if (sort == null || sort.getColumns().isEmpty()) {
            return Statistic.findAll().page(requestedPage).list();
        }
        return Statistic.findAll(sort).page(requestedPage).list();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    default List<Statistic> list(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") List<String> sort) {
        int requestedPage = Math.max(page, 0);
        int requestedSize = Math.min(Math.max(size, 1), 100);
        return list(Page.of(requestedPage, requestedSize), toSort(sort));
    }

    @MethodProperties(exposed = false)
    long count();

    @MethodProperties(exposed = false)
    Statistic get(Long id);

    @MethodProperties(exposed = false)
    Statistic add(Statistic stadistictistic);

    @MethodProperties(exposed = false)
    Statistic update(Long id, Statistic statistic);

    @MethodProperties(exposed = false)
    boolean delete(Long id);

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    default Response add(@Valid StatisticRequest request) {
        List<Statistic> existing =
                Statistic.findByApplicationAndUserId(request.application(), request.userId());
        boolean created = existing.isEmpty();
        Statistic statistic = created ? new Statistic() : existing.get(0);

        if (created) {
            statistic.userId = request.userId();
            statistic.userName = request.userName();
            statistic.application = request.application();
        }

        addDetails(statistic, request.details());

        if (created) {
            statistic.persist();
        }

        Hibernate.initialize(statistic.details);
        // Force the INSERT/UPDATE now so PersistenceExceptionMapper can handle database errors.
        statistic.flush();

        if (created) {
            return Response.created(URI.create("/statistic/" + statistic.id))
                    .entity(statistic)
                    .build();
        }

        return Response.ok(statistic).build();
    }

    private static void addDetails(Statistic statistic, List<DetailRequest> details) {
        if (details == null) {
            return;
        }

        for (DetailRequest detailRequest : details) {
            Detail detail = new Detail();
            detail.statusCode = detailRequest.statusCode();
            detail.userAgent = detailRequest.userAgent();
            detail.ip = detailRequest.ip();
            detail.value = detailRequest.value();
            detail.statistic = statistic;
            statistic.details.add(detail);
        }
    }

    @GET
    @Path("/user/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    default List<Statistic> findByUserId(@PathParam("userId") String userId) {
        return Statistic.findByUserId(userId);
    }

    @GET
    @Path("/application/{application}/user/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    default List<Statistic> findByApplicationAndUserId(
            @PathParam("application") String application, @PathParam("userId") String userId) {
        return Statistic.findByApplicationAndUserId(application, userId);
    }

    private static Sort toSort(List<String> sort) {
        Sort result = Sort.empty();
        if (sort == null) {
            return result;
        }
        for (String value : sort) {
            for (String field : value.split(",")) {
                String trimmed = field.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                boolean descending = trimmed.startsWith("-");
                String property = descending ? trimmed.substring(1) : trimmed;
                result =
                        result.and(
                                property, descending ? Direction.Descending : Direction.Ascending);
            }
        }
        return result;
    }
}
