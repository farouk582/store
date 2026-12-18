package com.store.web.dto;

public record ProductDto(
        Long id,
        String name,
        int price,
        int stock,
        String categoryName,
        String supplierName
) {
}
