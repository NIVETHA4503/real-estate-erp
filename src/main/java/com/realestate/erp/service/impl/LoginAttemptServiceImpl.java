package com.realestate.erp.service.impl;

import com.realestate.erp.constants.ConfigKeys;
import com.realestate.erp.entity.UserAccount;
import com.realestate.erp.enums.UserStatus;
import com.realestate.erp.repository.UserAccountRepository;
import com.realestate.erp.service.ApplicationConfigService;
import com.realestate.erp.service.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginAttemptServiceImpl implements LoginAttemptService {

    private static final long LOCK_DURATION_SECONDS = 15 * 60L;

    private final UserAccountRepository userAccountRepository;
    private final ApplicationConfigService applicationConfigService;

    @Override
    @Transactional
    public void registerFailure(UserAccount user, Instant now) {
        int maxAttempts = applicationConfigService.getInt(ConfigKeys.MAX_LOGIN_ATTEMPTS, 5);
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);
        if (attempts >= maxAttempts) {
            user.setStatus(UserStatus.LOCKED);
            user.setLockedUntil(now.plusSeconds(LOCK_DURATION_SECONDS));
            log.warn("Account locked after repeated failed logins userPublicId={}", user.getPublicId());
        }
        userAccountRepository.save(user);
    }

    @Override
    @Transactional
    public void reset(UserAccount user) {
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        if (user.getStatus() == UserStatus.LOCKED) {
            user.setStatus(UserStatus.ACTIVE);
        }
        userAccountRepository.save(user);
    }
}
