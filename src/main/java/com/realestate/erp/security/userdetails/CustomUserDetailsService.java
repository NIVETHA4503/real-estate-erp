package com.realestate.erp.security.userdetails;

import com.realestate.erp.entity.Permission;
import com.realestate.erp.entity.Role;
import com.realestate.erp.entity.UserAccount;
import com.realestate.erp.enums.UserStatus;
import com.realestate.erp.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Username may be "companyCode\\login" for AuthenticationManager flows
        throw new UsernameNotFoundException(
                "Use AuthService multi-tenant login. Composite username loading is not used directly: " + username);
    }

    @Transactional(readOnly = true)
    public AuthenticatedUser loadByPublicId(UUID userPublicId) {
        UserAccount user = userAccountRepository.findWithAccessByPublicId(userPublicId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userPublicId));
        return toAuthenticatedUser(user);
    }

    public AuthenticatedUser toAuthenticatedUser(UserAccount user) {
        Set<SimpleGrantedAuthority> authorities = new HashSet<>();
        for (Role role : user.getRoles()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getCode()));
            for (Permission permission : role.getPermissions()) {
                authorities.add(new SimpleGrantedAuthority(permission.getCode()));
            }
        }

        boolean locked = user.isLocked(Instant.now()) || user.getStatus() == UserStatus.LOCKED;
        boolean active = user.isActive()
                && user.getDeletedAt() == null
                && user.getStatus() == UserStatus.ACTIVE
                && !locked;

        return AuthenticatedUser.builder()
                .userId(user.getId())
                .userPublicId(user.getPublicId())
                .companyId(user.getCompany().getId())
                .companyPublicId(user.getCompany().getPublicId())
                .companyCode(user.getCompany().getCompanyCode())
                .username(user.getUsername())
                .email(user.getEmail())
                .password("") // never expose password hash in the security context
                .active(active)
                .locked(locked)
                .authorities(authorities)
                .build();
    }
}
