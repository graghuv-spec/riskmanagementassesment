package com.risk.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "institutions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Institution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long institutionId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String licenseNumber;

    @Column(name = "contact_email")
    private String contactEmail;

    @Column(name = "subscription_plan")
    private String subscriptionPlan;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "institution", cascade = CascadeType.ALL)
    private Set<User> users;

    @OneToMany(mappedBy = "institution", cascade = CascadeType.ALL)
    private Set<Borrower> borrowers;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (subscriptionPlan == null) {
            subscriptionPlan = "BASIC";
        }
    }
}
