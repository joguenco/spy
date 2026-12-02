package dev.joguenco.stadistic.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_stadistic_user_application",
                        columnNames = {"user_id", "application"}))
public class Stadistic extends PanacheEntity {
    @Column(name = "user_id")
    @NotBlank(message = "User ID cannot be blank") public String userId;

    @NotBlank(message = "User name cannot be blank") public String userName;

    @NotBlank(message = "Application cannot be blank") public String application;

    @OneToMany(mappedBy = "stadistic", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<Detail> details = new ArrayList<>();

    public static List<Stadistic> findByUserId(String userId) {
        return find("userId", userId).list();
    }

    public static List<Stadistic> findByApplicationAndUserId(String application, String userId) {
        return find("application = ?1 and userId = ?2", application, userId).list();
    }
}
