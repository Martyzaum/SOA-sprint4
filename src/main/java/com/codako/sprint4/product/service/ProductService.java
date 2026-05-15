package com.codako.sprint4.product.service;

import com.codako.sprint4.product.dto.ProductRequest;
import com.codako.sprint4.product.dto.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    Page<ProductResponse> list(String search, Pageable pageable);

    ProductResponse getById(Long id);

    ProductResponse create(ProductRequest request);

    ProductResponse update(Long id, ProductRequest request);

    void delete(Long id);

    ProductResponse decrementStock(Long id, int quantity);
}
