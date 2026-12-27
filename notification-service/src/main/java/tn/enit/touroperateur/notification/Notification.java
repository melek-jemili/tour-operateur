package tn.enit.touroperateur.notification;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(name = "notifications", uniqueConstraints = @UniqueConstraint(columnNames = {"bookingId", "status"}))
public class Notification extends PanacheEntity {
    public Long bookingId;
    public String status;
    public String message;
    public Instant createdAt;
}
