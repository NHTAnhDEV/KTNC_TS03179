package com.demo.junit;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - ProductService Unit Tests")
public class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    @Test
    @DisplayName("TC_JU_06: Them san pham moi hop le va chuan hoa ma viet hoa")
    void testCreateProductSuccess() {
        Product created = productService.create("sp005", "Tai nghe Sony", 500_000, 10, "Phu kien");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("SP005", created.getCode());
        assertEquals("Tai nghe Sony", created.getName());
    }

    @Test
    @DisplayName("TC_JU_07: Them san pham that bai khi trung ma san pham")
    void testCreateProductDuplicateCode() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.create("SP001", "San pham trung", 100_000, 5, "Test"));
        assertTrue(ex.getMessage().toLowerCase().contains("ton tai"));
    }

    @Test
    @DisplayName("TC_JU_08: Cap nhat san pham giu nguyen ma cua chinh minh")
    void testUpdateProductKeepOwnCode() {
        Product updated = productService.update(1, "SP001", "Laptop Gaming Updated", 20_000_000, 8, "Laptop");
        assertNotNull(updated);
        assertEquals(1, updated.getId());
        assertEquals("SP001", updated.getCode());
        assertEquals("Laptop Gaming Updated", updated.getName());
        assertEquals(20_000_000, updated.getPrice());
    }

    @Test
    @DisplayName("TC_JU_09: Tim kiem va xoa san pham (ton tai & khong ton tai)")
    void testSearchAndDeleteProduct() {
        List<Product> found = productService.search("SP001");
        assertFalse(found.isEmpty());
        assertEquals("SP001", found.get(0).getCode());

        assertTrue(productService.delete(1));
        assertFalse(productService.delete(999));
    }
}
