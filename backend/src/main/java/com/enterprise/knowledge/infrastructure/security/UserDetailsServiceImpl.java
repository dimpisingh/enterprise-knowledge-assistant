// infrastructure/security/UserDetailsServiceImpl.java
package com.enterprise.knowledge.infrastructure.security;

import com.enterprise.knowledge.domain.model.user.User;
import com.enterprise.knowledge.domain.port.outbound.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + usernameOrEmail));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.username())
                .password(user.passwordHash())
                .disabled(!user.active())
                .accountLocked(user.locked())
                .authorities(user.roles().stream()
                        .map(r -> new SimpleGrantedAuthority(r.name()))
                        .toList())
                .build();
    }
}