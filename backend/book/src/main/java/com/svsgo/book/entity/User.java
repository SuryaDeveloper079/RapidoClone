// package com.svsgo.book.entity;

// import jakarta.persistence.*;
// import lombok.Data;
// import lombok.NoArgsConstructor;
// import java.time.LocalDateTime;

// @Entity
// @Table(name = "users")
// @Data
// @NoArgsConstructor
// public class User {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;

//     @Column(name = "full_name")
//     private String fullName;

//     @Column(unique = true, nullable = false)
//     private String mobile;

//     @Enumerated(EnumType.STRING)
//     @Column(nullable = false)
//     private UserRole role;

//     @Column(name = "is_verified")
//     private boolean verified = false;

//     @Column(name = "is_active")
//     private boolean active = true;

//     // Location
//     @Column(name = "last_latitude")
//     private Double lastLatitude;

//     @Column(name = "last_longitude")
//     private Double lastLongitude;

//     // Driver specific
//     @Column(name = "vehicle_number")
//     private String vehicleNumber;

//     @Column(name = "vehicle_type")
//     private String vehicleType;

//     @Column(name = "is_online")
//     private boolean online = false;

//     @Column(name = "rating")
//     private Double rating = 5.0;

//     @Column(name = "total_rides")
//     private Integer totalRides = 0;

//     @Column(name = "created_at")
//     private LocalDateTime createdAt;

//     @PrePersist
//     protected void onCreate() {
//         createdAt = LocalDateTime.now();
//     }

//     public enum UserRole {
//         CUSTOMER, DRIVER
//     }
// }

package com.svsgo.book.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name")
    private String fullName;

    @Column(unique = true, nullable = false)
    private String mobile;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(name = "is_verified")
    private boolean verified = false;

    @Column(name = "is_active")
    private boolean active = true;

    @Column(name = "last_latitude")
    private Double lastLatitude;

    @Column(name = "last_longitude")
    private Double lastLongitude;

    // Driver specific
    @Column(name = "vehicle_number")
    private String vehicleNumber;

    @Column(name = "vehicle_type")
    private String vehicleType;

    @Column(name = "is_online")
    private boolean online = false;

    @Column(name = "rating")
    private Double rating = 5.0;

    @Column(name = "total_rides")
    private Integer totalRides = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum UserRole {
        CUSTOMER, DRIVER
    }

    // ── UserDetails impl (needed by Spring Security) ──────────────────────────
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return mobile;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}