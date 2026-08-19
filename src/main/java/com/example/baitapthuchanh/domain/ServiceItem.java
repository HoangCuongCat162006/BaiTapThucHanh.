package com.example.baitapthuchanh.domain;

import java.math.BigDecimal;

public record ServiceItem(Long id, String name, String description, BigDecimal price) {
}
