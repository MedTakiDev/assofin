package com.association.assofin.user.entity;

import com.association.assofin.role.entity.Role;
import jakarta.persistence.*;
import lombok.*;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
public class User implements UserDetails {

    @Id
    @GeneratedValue
    private Long id;
    private String firstname;
    private String lastname;
    private LocalDate birthDate;
    @Column(unique = true)
    private String email;
    private boolean enabled;
    private boolean accountLocked;
    private String password;

    private String username; // same as LDAP sAMAccountName
    private String domainName;


    @ManyToOne(fetch = FetchType.LAZY)
    private Role role;

    // Filled by JPA auditing (@EntityListeners(AuditingEntityListener.class) on this class)
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDate createdDate;
    @LastModifiedDate
    @Column(insertable = false)
    private LocalDate lastModifiedDate;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        // The role, prefixed with ROLE_ once, so hasRole("ADMIN") works
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
        // One authority per permission, for hasAuthority("role::read") and the like
        authorities.addAll(
                role.getRolePermissions().stream()
                        .map(rolePermission -> new SimpleGrantedAuthority(rolePermission.getPermission().getName()))
                        .toList()
        );
        return authorities;
    }
    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !accountLocked;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
