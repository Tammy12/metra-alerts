package com.example.metra_alerts.controller;

import com.example.metra_alerts.scheduler.Scheduler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestSchedulerController {
    private Scheduler schedulerService;

    @GetMapping("/schedule")
    public void getSchedule() {
//        schedulerService.callMetraApi();
    }

}
