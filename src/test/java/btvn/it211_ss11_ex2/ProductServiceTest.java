package btvn.it211_ss11_ex2;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    void shouldAddStockSuccessfully() {

        ProductService.Product product =
                new ProductService.Product("P001",100);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        int result =
                productService.updateStock("P001",50);

        assertThat(result)
                .isEqualTo(150);

        verify(productRepository)
                .save(product);
    }

    @Test
    void shouldSubtractStockSuccessfully() {

        ProductService.Product product =
                new ProductService.Product("P001",100);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        int result =
                productService.updateStock("P001",-30);

        assertThat(result)
                .isEqualTo(70);

        verify(productRepository)
                .save(product);
    }

    @Test
    void shouldThrowExceptionWhenStockBecomesNegative() {

        ProductService.Product product =
                new ProductService.Product("P001",20);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        assertThatThrownBy(
                () -> productService.updateStock("P001",-50)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(
                        "Resulting stock would be negative"
                );

        verify(productRepository,never())
                .save(any());
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {

        when(productRepository.findById("P001"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> productService.updateStock("P001",20)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(
                        "Product not found with ID: P001"
                );

        verify(productRepository,never())
                .save(any());
    }

    @Test
    void shouldCallSaveAfterUpdate() {

        ProductService.Product product =
                new ProductService.Product("P001",100);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        productService.updateStock("P001",10);

        verify(productRepository,times(1))
                .save(product);
    }
}
