package com.demo.springjpa;

import com.demo.springjpa.dto.ProductDTO;
import com.demo.springjpa.dto.ProductSearchCriteria;
import com.demo.springjpa.entity.Product;
import com.demo.springjpa.repository.ProductRepository;
import com.demo.springjpa.repository.ProductSpecification;
import com.demo.springjpa.service.ProductService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests covering every query technique in the project.
 *
 * Uses H2 in-memory DB – no external DB required.
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductQueryTests {

    @Autowired ProductRepository repo;
    @Autowired ProductService    service;

    // ── helpers ──────────────────────────────────────────────────────────────

    private ProductDTO buildDTO(String name, String cat, double price, int stock) {
        return ProductDTO.builder()
                         .name(name).category(cat)
                         .price(BigDecimal.valueOf(price))
                         .stockQuantity(stock).active(true).build();
    }

    // ════════════════════════════════════════════════════════════════════════
    // 1. CRUD
    // ════════════════════════════════════════════════════════════════════════

    @Test @Order(1)
    void crudCreate() {
        long before = repo.count();
        ProductDTO dto = buildDTO("Test Widget", "Gadgets", 19.99, 10);
        ProductDTO created = service.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Test Widget");
        assertThat(repo.count()).isEqualTo(before + 1);
    }

    @Test @Order(2)
    void crudFindById() {
        ProductDTO dto = service.create(buildDTO("FindMe", "Gadgets", 9.99, 5));
        ProductDTO found = service.findById(dto.getId());
        assertThat(found.getName()).isEqualTo("FindMe");
    }

    @Test @Order(3)
    void crudFindAll_paged() {
        Page<ProductDTO> page = service.findAll(0, 5, "price", "asc");
        assertThat(page.getContent()).isNotEmpty();
        assertThat(page.getSize()).isEqualTo(5);
    }

    @Test @Order(4)
    void crudUpdate() {
        ProductDTO dto = service.create(buildDTO("OldName", "Gadgets", 5.00, 1));
        dto.setName("NewName");
        dto.setPrice(BigDecimal.valueOf(9.99));
        ProductDTO updated = service.update(dto.getId(), dto);
        assertThat(updated.getName()).isEqualTo("NewName");
        assertThat(updated.getPrice()).isEqualByComparingTo("9.99");
    }

    @Test @Order(5)
    void crudDelete() {
        ProductDTO dto = service.create(buildDTO("DeleteMe", "Trash", 1.00, 0));
        service.delete(dto.getId());
        assertThatThrownBy(() -> service.findById(dto.getId()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    // ════════════════════════════════════════════════════════════════════════
    // 2. Derived Query Methods
    // ════════════════════════════════════════════════════════════════════════

    @Test @Order(10)
    void derivedFindByCategory() {
        List<ProductDTO> results = service.findByCategory("Electronics");
        assertThat(results).isNotEmpty();
        assertThat(results).allMatch(p -> p.getCategory().equals("Electronics"));
    }

    @Test @Order(11)
    void derivedFindByNameKeyword() {
        List<ProductDTO> results = service.findByNameKeyword("mouse");
        assertThat(results).anyMatch(p -> p.getName().toLowerCase().contains("mouse"));
    }

    @Test @Order(12)
    void derivedFindActive() {
        List<ProductDTO> active = service.findActive();
        assertThat(active).allMatch(ProductDTO::isActive);
    }

    @Test @Order(13)
    void derivedFindByPriceRange() {
        List<ProductDTO> results = service.findByPriceRange(
            BigDecimal.valueOf(20), BigDecimal.valueOf(100));
        assertThat(results).allMatch(p ->
            p.getPrice().compareTo(BigDecimal.valueOf(20)) >= 0 &&
            p.getPrice().compareTo(BigDecimal.valueOf(100)) <= 0
        );
    }

    @Test @Order(14)
    void derivedTop3Expensive() {
        List<ProductDTO> top3 = service.findTop3MostExpensiveActive();
        assertThat(top3).hasSizeLessThanOrEqualTo(3);
    }

    @Test @Order(15)
    void derivedCountByCategory() {
        long count = service.countByCategory("Electronics");
        assertThat(count).isGreaterThan(0);
    }

    @Test @Order(16)
    void derivedExistsByName() {
        assertThat(service.existsByName("Laptop Pro 15")).isTrue();
        assertThat(service.existsByName("NonExistent XYZ999")).isFalse();
    }

    @Test @Order(17)
    void derivedFindByCategoryPaged() {
        Page<ProductDTO> page = service.findByCategoryPaged("Electronics", 0, 3);
        assertThat(page.getContent()).isNotEmpty();
        assertThat(page.getContent().size()).isLessThanOrEqualTo(3);
    }

    // ════════════════════════════════════════════════════════════════════════
    // 3. @Query (JPQL)
    // ════════════════════════════════════════════════════════════════════════

    @Test @Order(20)
    void jpqlSearchByName() {
        List<ProductDTO> results = service.searchByNameJpql("desk");
        assertThat(results).anyMatch(p -> p.getName().toLowerCase().contains("desk"));
    }

    @Test @Order(21)
    void jpqlPriceRange() {
        List<ProductDTO> results = service.findByPriceRangeJpql(
            BigDecimal.valueOf(40), BigDecimal.valueOf(300));
        assertThat(results).isNotEmpty();
    }

    @Test @Order(22)
    void jpqlAveragePriceByCategory() {
        var avgs = service.getAveragePriceByCategory();
        assertThat(avgs).isNotEmpty();
        assertThat(avgs.get(0)).containsKeys("category", "averagePrice");
    }

    // ════════════════════════════════════════════════════════════════════════
    // 3b. @Query (Native SQL)
    // ════════════════════════════════════════════════════════════════════════

    @Test @Order(23)
    void nativeLowStockQuery() {
        List<ProductDTO> lowStock = service.getLowStockProducts(10);
        assertThat(lowStock).allMatch(p -> p.getStockQuantity() < 10);
    }

    // ════════════════════════════════════════════════════════════════════════
    // 4. Named Queries
    // ════════════════════════════════════════════════════════════════════════

    @Test @Order(30)
    void namedQueryFindByCategoryIgnoreCase() {
        List<ProductDTO> upper = service.findByCategoryNamedQuery("BOOKS");
        List<ProductDTO> lower = service.findByCategoryNamedQuery("books");
        assertThat(upper).hasSameSizeAs(lower);
        assertThat(upper).isNotEmpty();
    }

    @Test @Order(31)
    void namedQueryFindActiveUnderPrice() {
        List<ProductDTO> results = service.findActiveUnderPrice(BigDecimal.valueOf(100));
        assertThat(results).allMatch(p -> p.getPrice().compareTo(BigDecimal.valueOf(100)) < 0);
        assertThat(results).allMatch(ProductDTO::isActive);
    }

    @Test @Order(32)
    @Transactional
    void namedQueryUpdateStock() {
        ProductDTO dto = service.create(buildDTO("StockItem", "Gadgets", 15.00, 50));
        int rows = service.updateStock(dto.getId(), 99);
        assertThat(rows).isEqualTo(1);
    }




   
}
