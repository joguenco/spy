package dev.joguenco.stadistic.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        uniqueConstraints = @UniqueConstraint(
    name = "uk_stadistic_user_application",
    columnNames = {"user_id", "application"}
))
public class Stadistic extends PanacheEntity {
    @Column(name = "user_id")
    public String userId;
    public String userName;
    public String application;

    @OneToMany(mappedBy = "stadistic", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<Detail> details = new ArrayList<>();
}
