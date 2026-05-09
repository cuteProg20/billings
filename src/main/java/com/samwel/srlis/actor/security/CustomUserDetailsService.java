package com.samwel.srlis.actor.security;

import com.samwel.srlis.actor.entity.junction.RolePermission;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.entity.junction.UserRole;
import com.samwel.srlis.actor.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Attempting to load user by email: {}", email);

        // Use the JOIN FETCH query so userRoles -> role -> rolePermissions -> permission
        // are all loaded eagerly in one SQL statement. This eliminates all lazy-init
        // calls during authority mapping and prevents ConcurrentModificationException.
        User user = userRepository.findByEmailWithAuthorities(email)
                .orElseThrow(() -> {
                    log.warn("Login failure: User not found for email: {}", email);
                    return new UsernameNotFoundException("Invalid credentials or user not found.");
                });

        if (!"ACTIVE".equalsIgnoreCase(user.getAccountStatus())) {
            log.warn("Login rejected: User {} account status is {}.", email, user.getAccountStatus());
            throw new UsernameNotFoundException("Account is currently inactive or pending approval.");
        }

        Collection<? extends GrantedAuthority> authorities = getAuthorities(user);
        return new CustomUserDetails(user, authorities);
    }

    private Collection<? extends GrantedAuthority> getAuthorities(User user) {
        // All collections are already materialized by the JOIN FETCH query above,
        // so streaming directly is safe — no lazy loads will be triggered here.

        List<UserRole> userRoles = user.getUserRoles().stream().toList();

        // ROLE_ authorities
        Stream<GrantedAuthority> roleStream = userRoles.stream()
                .map(UserRole::getRole)
                .map(role -> (GrantedAuthority)
                        new SimpleGrantedAuthority("ROLE_" + role.getName().toUpperCase()));

        // Permission authorities
        Stream<GrantedAuthority> permissionStream = userRoles.stream()
                .map(UserRole::getRole)
                .flatMap(role -> role.getRolePermissions().stream())
                .map(RolePermission::getPermission)
                .map(permission -> (GrantedAuthority)
                        new SimpleGrantedAuthority(permission.getName()));

        return Stream.concat(roleStream, permissionStream)
                .distinct()
                .collect(Collectors.toList());
    }
}