package com.zorvyn.financedashboard.controller;

import com.zorvyn.financedashboard.dto.response.ApiResponse;
import com.zorvyn.financedashboard.dto.response.CategorySummaryResponse;
import com.zorvyn.financedashboard.dto.response.DashboardSummaryResponse;
import com.zorvyn.financedashboard.dto.response.MonthlyTrendResponse;
import com.zorvyn.financedashboard.service.DashboardService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard summary fetched successfully", dashboardService.getSummary()));
    }

    @GetMapping("/category-summary")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    public ResponseEntity<ApiResponse<List<CategorySummaryResponse>>> getCategorySummary() {
        return ResponseEntity.ok(ApiResponse.success("Category summary fetched successfully", dashboardService.getCategorySummary()));
    }

    @GetMapping("/monthly-trends")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    public ResponseEntity<ApiResponse<List<MonthlyTrendResponse>>> getMonthlyTrends() {
        return ResponseEntity.ok(ApiResponse.success("Monthly trends fetched successfully", dashboardService.getMonthlyTrends()));
    }

    @GetMapping("/recent-activity")
    public ResponseEntity<ApiResponse<List<?>>> getRecentActivity(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.success("Recent activity fetched successfully", dashboardService.getRecentActivity(limit)));
    }
}
