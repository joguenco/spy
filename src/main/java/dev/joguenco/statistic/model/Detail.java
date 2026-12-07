package dev.joguenco.statistic.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.util.Date;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
public class Detail extends PanacheEntity {

    @NotNull(message = "Date cannot be null") public Date date = new Date();

    @Column(name = "status_code")
    @NotNull(message = "Status code cannot be null") public Long statusCode;

    @Column(name = "user_agent")
    public String userAgent;

    public String ip;

    @Column(length = 3600)
    public String value;

    @JsonIgnore
    @OnDelete(action = OnDeleteAction.CASCADE)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "statistic_id")
    public Statistic statistic;
}
