package com.codako.sprint4.product.service;

import com.codako.sprint4.exception.BusinessException;
import com.codako.sprint4.exception.NotFoundException;
import com.codako.sprint4.product.dto.ProductRequest;
import com.codako.sprint4.product.dto.ProductResponse;
import com.codako.sprint4.product.entity.Product;
import com.codako.sprint4.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public Page<ProductResponse> list(String search, Pageable pageable) {
        Page<Product> page = (search == null || search.isBlank())
                ? productRepository.findAll(pageable)
                : productRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
        return page.map(ProductResponse::fromEntity);
    }

    @Override
    public ProductResponse getById(Long id) {
        return ProductResponse.fromEntity(findOrThrow(id));
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .stock(request.stock())
                .active(request.active() == null ? true : request.active())
                .build();
        return ProductResponse.fromEntity(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findOrThrow(id);
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());
        if (request.active() != null) product.setActive(request.active());
        return ProductResponse.fromEntity(product);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product product = findOrThrow(id);
        productRepository.delete(product);
    }

    @Override
    @Transactional
    public ProductResponse decrementStock(Long id, int quantity) {
        if (quantity <= 0) {
            throw new BusinessException("Quantidade a decrementar deve ser positiva");
        }
        Product product = findOrThrow(id);
        int newStock = product.getStock() - quantity;
        if (newStock < 0) {
            throw new BusinessException("Estoque insuficiente para o produto " + product.getName());
        }
        product.setStock(newStock);
        return ProductResponse.fromEntity(product);
    }

    private Product findOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado: id=" + id));
    }
}
