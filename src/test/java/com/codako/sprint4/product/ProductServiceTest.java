package com.codako.sprint4.product;

import com.codako.sprint4.exception.BusinessException;
import com.codako.sprint4.exception.NotFoundException;
import com.codako.sprint4.product.dto.ProductRequest;
import com.codako.sprint4.product.dto.ProductResponse;
import com.codako.sprint4.product.entity.Product;
import com.codako.sprint4.product.repository.ProductRepository;
import com.codako.sprint4.product.service.ProductServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock ProductRepository productRepository;
    @InjectMocks ProductServiceImpl productService;

    private Product sampleProduct() {
        return Product.builder()
                .id(1L)
                .name("Caneca")
                .description("Cerâmica")
                .price(new BigDecimal("29.90"))
                .stock(10)
                .active(true)
                .build();
    }

    @Test
    @DisplayName("list sem search usa findAll")
    void listWithoutSearchUsesFindAll() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(sampleProduct()));
        when(productRepository.findAll(pageable)).thenReturn(page);

        Page<ProductResponse> result = productService.list(null, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).name()).isEqualTo("Caneca");
        verify(productRepository, never()).findByNameContainingIgnoreCase(any(), any());
    }

    @Test
    @DisplayName("list com search delega para findByNameContainingIgnoreCase")
    void listWithSearchUsesFilter() {
        Pageable pageable = PageRequest.of(0, 10);
        when(productRepository.findByNameContainingIgnoreCase(eq("can"), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(sampleProduct())));

        Page<ProductResponse> result = productService.list("  can  ", pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(productRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("getById lança NotFoundException quando não existe")
    void getByIdNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.getById(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("create persiste produto com active default=true")
    void createSetsActiveDefault() {
        ProductRequest req = new ProductRequest("Caneca", "desc", new BigDecimal("29.9"), 5, null);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(123L);
            return p;
        });

        ProductResponse response = productService.create(req);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertThat(captor.getValue().getActive()).isTrue();
        assertThat(response.id()).isEqualTo(123L);
    }

    @Test
    @DisplayName("update altera campos quando produto existe")
    void updateModifiesFields() {
        Product existing = sampleProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        ProductRequest req = new ProductRequest("NovoNome", "nova desc",
                new BigDecimal("99.9"), 20, false);

        ProductResponse response = productService.update(1L, req);

        assertThat(existing.getName()).isEqualTo("NovoNome");
        assertThat(existing.getStock()).isEqualTo(20);
        assertThat(existing.getActive()).isFalse();
        assertThat(response.name()).isEqualTo("NovoNome");
    }

    @Test
    @DisplayName("delete chama repo.delete quando existe")
    void deleteRemovesWhenExists() {
        Product existing = sampleProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));

        productService.delete(1L);

        verify(productRepository).delete(existing);
    }

    @Test
    @DisplayName("decrementStock subtrai quantidade")
    void decrementStockHappyPath() {
        Product existing = sampleProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));

        ProductResponse response = productService.decrementStock(1L, 3);

        assertThat(existing.getStock()).isEqualTo(7);
        assertThat(response.stock()).isEqualTo(7);
    }

    @Test
    @DisplayName("decrementStock lança BusinessException quando estoque insuficiente")
    void decrementStockBlocksWhenInsufficient() {
        Product existing = sampleProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> productService.decrementStock(1L, 999))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Estoque insuficiente");
    }

    @Test
    @DisplayName("decrementStock recusa quantidade não positiva")
    void decrementStockRejectsNonPositive() {
        assertThatThrownBy(() -> productService.decrementStock(1L, 0))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("positiva");
        verify(productRepository, never()).findById(any());
    }
}
