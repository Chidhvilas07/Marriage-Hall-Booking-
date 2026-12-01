package com.example.marriagehall.dto;

import java.math.BigDecimal;

public record SummaryDTO(long total, long confirmed, long pending, long cancelled, BigDecimal confirmedRevenue) {}
