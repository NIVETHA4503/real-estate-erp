package com.realestate.erp.notification;

import com.realestate.erp.exception.BusinessException;
import com.realestate.erp.enums.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final List<NotificationStrategy> strategies;

    @Override
    public void notify(NotificationRequest request, NotificationChannel... channels) {
        if (channels == null || channels.length == 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "At least one notification channel is required");
        }
        Map<NotificationChannel, NotificationStrategy> byChannel = indexStrategies();
        for (NotificationChannel channel : channels) {
            NotificationStrategy strategy = byChannel.get(channel);
            if (strategy == null) {
                log.warn("No notification strategy registered for channel {}", channel);
                continue;
            }
            strategy.send(request);
        }
    }

    private Map<NotificationChannel, NotificationStrategy> indexStrategies() {
        Map<NotificationChannel, NotificationStrategy> map = new EnumMap<>(NotificationChannel.class);
        for (NotificationStrategy strategy : strategies) {
            map.put(strategy.getChannel(), strategy);
        }
        return map;
    }
}
