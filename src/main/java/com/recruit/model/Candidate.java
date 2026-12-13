package com.recruit.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

@Entity
@Table(name = "candidates", indexes = {
        @Index(name = "idx_phone", columnList = "phone"),
        @Index(name = "idx_current_company", columnList = "current_company"),
        @Index(name = "idx_preferred_role", columnList = "preferred_role"),
        @Index(name = "idx_experience", columnList = "total_experience_years"),
        @Index(name = "idx_willing_to_work", columnList = "willing_to_work")
})
@Getter
@Setter
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false)
    private String fullName;

    @NotBlank
    @Email
    @Size(max = 255)
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank
    @Size(max = 20)
    @Pattern(regexp = "^(?=(?:\\D*\\d){7})\\+?[0-9 ()-]{7,20}$", message = "must contain at least seven digits")
    @Column(nullable = false, length = 20)
    private String phone;

    @NotNull
    @Pattern(regexp = "Male|Female|Other|Prefer not to say")
    @Column(length = 20, nullable = false)
    private String gender = "Prefer not to say";

    @URL
    @Size(max = 500)
    @Column(length = 500)
    private String profilePictureUrl;

    @NotNull
    @Column(nullable = false)
    private Boolean emailVerified = false;

    @NotNull
    @Column(nullable = false)
    private Boolean phoneVerified = false;

    private Instant emailVerifiedAt;
    private Instant phoneVerifiedAt;

    @NotNull
    @Column(nullable = false)
    private Boolean willingToWork = true;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer noticePeriodDays = 30;

    @NotNull
    @Column(nullable = false)
    private Boolean willingToRelocate = false;

    @NotNull
    @PositiveOrZero
    @Max(100)
    @Column(nullable = false)
    private Integer willingToTravelPercentage = 0;

    @Size(max = 255)
    private String currentCompany;

    @Size(max = 255)
    private String currentDesignation;

    @Size(max = 255)
    private String currentLocation;

    @PositiveOrZero
    @Digits(integer = 10, fraction = 2)
    @Column(precision = 12, scale = 2)
    private BigDecimal currentSalary;

    @Size(max = 255)
    private String currentIndustry;

    @PositiveOrZero
    @Digits(integer = 10, fraction = 2)
    @Column(precision = 12, scale = 2)
    private BigDecimal minimumExpectedSalary;

    @Size(max = 255)
    private String preferredRole;

    @PositiveOrZero
    private Integer totalExperienceYears;

    @Size(max = 65535)
    @Column(columnDefinition = "TEXT")
    private String profileSummary;

    @URL
    @Size(max = 500)
    @Column(length = 500)
    private String resumeFileUrl;

    @Column(nullable = false, updatable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Instant createdAt;

    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Instant updatedAt;

    private Instant lastActiveAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
