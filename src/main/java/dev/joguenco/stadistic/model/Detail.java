package dev.joguenco.stadistic.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

import java.util.Date;

@Entity
public class Detail extends PanacheEntity{
    public Date date;
    @Column(name = "status_code")
    public Long statusCode;
    @Column(name = "user_agent")
    public String userAgent;
    public String ip;
    public String value;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stadistic_id")
    public Stadistic stadistic;
}
