package com.banking.core.controller;

import com.banking.core.entity.RevenueEntry;
import com.banking.core.entity.RevenueType;
import com.banking.core.service.IRevenueService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/revenue")
@RequiredArgsConstructor
public class RevenueController {

    private final IRevenueService revenueService;

    @GetMapping("/monthly")
    public ResponseEntity<BigDecimal> getMonthlyRevenue(
            @RequestParam String country,
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(revenueService.calculateMonthlyRevenue(country, month, year));
    }

    @GetMapping("/breakdown")
    public ResponseEntity<Map<RevenueType, BigDecimal>> getRevenueBreakdown() {
        return ResponseEntity.ok(revenueService.getRevenueBreakdown());
    }

    @GetMapping("/history")
    public ResponseEntity<List<RevenueEntry>> getRevenueHistory(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(revenueService.getRevenueHistory(from, to));
    }
}
