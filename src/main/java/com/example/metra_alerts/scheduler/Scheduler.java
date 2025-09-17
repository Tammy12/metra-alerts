package com.example.metra_alerts.scheduler;


import com.example.metra_alerts.service.AlertForwardingService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
@AllArgsConstructor
public class Scheduler {
    private AlertForwardingService alertForwardingService;
    // COMMENT: use the @Slf4j annotation at the top of the class which gets you this easier
    private static Logger log = LoggerFactory.getLogger(Scheduler.class);

    // COMMENT: make this configurable in your application.yml file.
    // That will make testing easier too because you'll be able to set it to a shorter interval for tests
    // Hint: you'll want to use fixedRateString with Spring-style "${...}" placeholders I think (look at the javadoc)
    @Scheduled(fixedRate = 600000) // every 10 minutes (600 seconds)
    public void schedule() {
        log.info("Hello {}", LocalTime.now());
        alertForwardingService.sendAlerts();
    }
}
