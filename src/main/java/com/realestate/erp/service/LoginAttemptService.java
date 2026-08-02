package com.realestate.erp.service;

import com.realestate.erp.entity.UserAccount;

import java.time.Instant;

public interface LoginAttemptService {

    void registerFailure(UserAccount user, Instant now);

    void reset(UserAccount user);
}
