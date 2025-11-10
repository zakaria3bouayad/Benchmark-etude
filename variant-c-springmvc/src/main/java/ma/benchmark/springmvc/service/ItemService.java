package ma.benchmark.springmvc.service;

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

@Service
@RequiredArgsConstructor
public class ItemService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ItemService.class);

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public Page<ItemDto> findAll(Integer categoryId, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);

        Page<Item> pageResult = categoryId == null
            ? itemRepository.findAll(pageable)
            : itemRepository.findByCategoryId(categoryId.longValue(), pageable);

        return pageResult.map(this::toDto);
    }

    @Transactional(readOnly = true)
    public ItemDto findById(Long id) {
        return itemRepository
            .findById(id)
            .map(this::toDto)
            .orElse(null);
    }

    @Transactional
    public ItemDto create(ItemDto dto) {
        Category category = categoryRepository
            .findById(dto.getCategoryId())
            .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        Item entity = new Item();
        entity.setSku(dto.getSku());
        entity.setName(dto.getName());
        entity.setPrice(dto.getPrice());
        entity.setStock(dto.getStock());
        entity.setCategory(category);

        Item saved = itemRepository.save(entity);
        LOGGER.info("Created item {}", saved.getId());
        return toDto(saved);
    }

    @Transactional
    public ItemDto update(Long id, ItemDto dto) {
        return itemRepository
            .findById(id)
            .map(existing -> {
                if (dto.getCategoryId() != null && !dto.getCategoryId().equals(existing.getCategory().getId())) {
                    Category newCategory = categoryRepository
                        .findById(dto.getCategoryId())
                        .orElseThrow(() -> new IllegalArgumentException("Category not found"));
                    existing.setCategory(newCategory);
                }

                existing.setSku(dto.getSku());
                existing.setName(dto.getName());
                existing.setPrice(dto.getPrice());
                existing.setStock(dto.getStock());

                Item saved = itemRepository.save(existing);
                LOGGER.info("Updated item {}", id);
                return toDto(saved);
            })
            .orElse(null);
    }

    @Transactional
    public boolean delete(Long id) {
        if (!itemRepository.existsById(id)) {
            return false;
        }
        itemRepository.deleteById(id);
        LOGGER.info("Deleted item {}", id);
        return true;
    }

    private ItemDto toDto(Item item) {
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

