// File: com.medvault.service.CustomUserDetailsService.java

package com.medvault.service;

import com.medvault.model.User;
import com.medvault.repository.UserRepository;
import com.medvault.security.UserPrincipal; // ✅ Make sure this import is correct
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> 
                        new UsernameNotFoundException("User not found with username or email: " + usernameOrEmail));

        // ✅ THE FIX: Ensure it returns a UserPrincipal
        return new UserPrincipal(user);
    }
}