package com.realestate.erp.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NoOpEmailService implements EmailService {

    @Override
    public void send(EmailMessage message) {
        log.info("EMAIL (noop) to={} subject={}", message.to(), message.subject());
    }
}
