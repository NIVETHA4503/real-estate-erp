package com.realestate.erp.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NoOpSmsService implements SmsService {

    @Override
    public void send(SmsMessage message) {
        log.info("SMS (noop) to={} length={}", message.toMobile(),
                message.message() == null ? 0 : message.message().length());
    }
}
