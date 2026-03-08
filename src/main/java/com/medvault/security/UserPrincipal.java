// File: src/main/java/com/medvault/security/UserPrincipal.java

package com.medvault.security;

import com.medvault.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.stream.Collectors;

public class UserPrincipal implements UserDetails {

    private final User user;

    public UserPrincipal(User user) {
        this.user = user;
    }

    // Custom method to get the user ID, which is very useful
    public Long getId() {
        return user.getId();
    }

    // --- Implementation of UserDetails Methods ---

    @Override
    public String getUsername() {
        // Using email for login is standard practice
        return user.getEmail(); 
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // This correctly maps your User's Roles to Spring Security's GrantedAuthority
        return user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName().name()))
                .collect(Collectors.toList());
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
        // This correctly links the user's active status to their ability to log in
        return user.getIsActive();
    }
}