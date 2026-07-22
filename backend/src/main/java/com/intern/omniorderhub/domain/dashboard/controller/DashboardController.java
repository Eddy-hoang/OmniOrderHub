package com.intern.omniorderhub.domain.dashboard.controller;

import com.intern.omniorderhub.domain.dashboard.dto.DashboardResponse;
import com.intern.omniorderhub.domain.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Slf4j
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard() {
        log.info("Getting dashboard data...");
        return ResponseEntity.ok(dashboardService.getDashboardData());
    }
}