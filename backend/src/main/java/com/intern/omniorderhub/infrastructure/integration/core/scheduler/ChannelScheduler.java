package com.intern.omniorderhub.infrastructure.integration.core.scheduler;

import com.intern.omniorderhub.infrastructure.integration.core.service.ChannelSyncService;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class ChannelScheduler {
    private final ChannelSyncService syncService;

    public ChannelScheduler(ChannelSyncService syncService) {
        this.syncService = syncService;
    }

    @Scheduled(fixedDelay = 300000) // 5 phút
    public void syncAll() {
        syncService.syncShopeeOrders();
        // syncService.syncTikTokOrders();
    }
}
