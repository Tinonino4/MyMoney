package com.mymoney.domain.service;

import com.mymoney.domain.exception.DomainException;
import com.mymoney.domain.model.Category;
import com.mymoney.domain.port.out.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ManageCategoriesService Unit Tests")
class ManageCategoriesServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ManageCategoriesService categoryService;

    private UUID userId;
    private UUID categoryId;
    private Category testCategory;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        categoryId = UUID.randomUUID();
        testCategory = new Category();
        testCategory.setId(categoryId);
        testCategory.setUserId(userId);
        testCategory.setName("Food");
        testCategory.setType("expense");
    }

    @Test
    @DisplayName("Should find all categories by user or system")
    void shouldFindAllByUser() {
        // Arrange
        when(categoryRepository.findByUserIdOrSystem(userId)).thenReturn(List.of(testCategory));

        // Act
        List<Category> results = categoryService.findAllByUser(userId);

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getId()).isEqualTo(categoryId);
    }

    @Test
    @DisplayName("Should create category successfully")
    void shouldCreateCategory() {
        // Arrange
        when(categoryRepository.save(any(Category.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Category result = categoryService.create(userId, null, "Transport", "expense", "#FF0000", "car");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Transport");
        assertThat(result.getUserId()).isEqualTo(userId);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("Should update category successfully")
    void shouldUpdateCategory() {
        // Arrange
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(any(Category.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Category updated = categoryService.update(userId, categoryId, null, "Groceries", "expense", "#00FF00", "shop");

        // Assert
        assertThat(updated.getName()).isEqualTo("Groceries");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("Should throw DomainException when updating category of another user")
    void shouldThrowWhenUpdatingAnotherUserCategory() {
        // Arrange
        testCategory.setUserId(UUID.randomUUID());
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));

        // Act & Assert
        assertThatThrownBy(() -> categoryService.update(userId, categoryId, null, "New Name", "expense", null, null))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Cannot modify a category that belongs to another user");
    }

    @Test
    @DisplayName("Should delete category without transactions")
    void shouldDeleteCategoryWithoutTransactions() {
        // Arrange
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.countTransactionsByCategoryId(categoryId)).thenReturn(0L);

        // Act
        categoryService.delete(userId, categoryId, null);

        // Assert
        verify(categoryRepository).delete(categoryId);
        verify(categoryRepository, never()).reassignTransactions(any(), any());
    }

    @Test
    @DisplayName("Should delete category and reassign transactions")
    void shouldDeleteAndReassignTransactions() {
        // Arrange
        UUID targetId = UUID.randomUUID();
        Category target = new Category();
        target.setId(targetId);
        target.setUserId(userId);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.countTransactionsByCategoryId(categoryId)).thenReturn(5L);
        when(categoryRepository.findById(targetId)).thenReturn(Optional.of(target));

        // Act
        categoryService.delete(userId, categoryId, targetId);

        // Assert
        verify(categoryRepository).reassignTransactions(categoryId, targetId);
        verify(categoryRepository).delete(categoryId);
    }

    @Test
    @DisplayName("Should throw DomainException when deleting in-use category without reassignToId")
    void shouldThrowWhenDeletingInUseWithoutReassign() {
        // Arrange
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.countTransactionsByCategoryId(categoryId)).thenReturn(5L);

        // Act & Assert
        assertThatThrownBy(() -> categoryService.delete(userId, categoryId, null))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Category has 5 transactions. Provide a reassignToId.");
    }
}
