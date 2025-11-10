package ma.benchmark.springmvc.service;

import com.example.common.dto.CategoryDto;
import com.example.common.dto.ItemDto;
import com.example.common.entity.Category;
import com.example.common.entity.Item;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ma.benchmark.springmvc.repository.CategoryRepository;
import ma.benchmark.springmvc.repository.ItemRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    @Transactional(readOnly = true)
    public Page<CategoryDto> findAll(int page, int size) {
        return categoryRepository
            .findAll(PageRequest.of(page, size))
            .map(this::toDtoBasic);
    }

    @Transactional(readOnly = true)
    public CategoryDto findById(Long id, boolean withItems) {
        Category category = withItems
            ? categoryRepository.findWithItemsById(id).orElse(null)
            : categoryRepository.findById(id).orElse(null);

        if (category == null) {
            return null;
        }

        return withItems ? toDtoFull(category) : toDtoBasic(category);
    }

    @Transactional
    public CategoryDto create(CategoryDto dto) {
        Category entity = new Category();
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        Category saved = categoryRepository.save(entity);
        LOGGER.info("Created category {}", saved.getId());
        return toDtoBasic(saved);
    }

    @Transactional
    public CategoryDto update(Long id, CategoryDto dto) {
        return categoryRepository
            .findById(id)
            .map(existing -> {
                existing.setCode(dto.getCode());
                existing.setName(dto.getName());
                Category saved = categoryRepository.save(existing);
                LOGGER.info("Updated category {}", id);
                return toDtoBasic(saved);
            })
            .orElse(null);
    }

    @Transactional
    public boolean delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            return false;
        }
        categoryRepository.deleteById(id);
        LOGGER.info("Deleted category {}", id);
        return true;
    }

    @Transactional(readOnly = true)
    public Page<ItemDto> findItems(Long categoryId, int page, int size) {
        return itemRepository
            .findByCategoryId(categoryId, PageRequest.of(page, size))
            .map(this::toItemDto);
    }

    private CategoryDto toDtoBasic(Category category) {
        return CategoryDto.builder()
            .id(category.getId())
            .code(category.getCode())
            .name(category.getName())
            .updatedAt(category.getUpdatedAt())
            .build();
    }

    private CategoryDto toDtoFull(Category category) {
        List<ItemDto> items = category
            .getItems()
            .stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());

        return CategoryDto.builder()
            .id(category.getId())
            .code(category.getCode())
            .name(category.getName())
            .updatedAt(category.getUpdatedAt())
            .items(items)
            .build();
    }

    private ItemDto toItemDto(Item item) {
        return ItemDto.builder()
            .id(item.getId())
            .sku(item.getSku())
            .name(item.getName())
            .price(item.getPrice())
            .stock(item.getStock())
            .categoryId(item.getCategory().getId())
            .updatedAt(item.getUpdatedAt())
            .build();
    }
}

