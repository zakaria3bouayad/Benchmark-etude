package ma.benchmark.jersey.service;

import com.example.common.dto.CategoryDto;
import com.example.common.dto.ItemDto;
import com.example.common.entity.Category;
import com.example.common.entity.Item;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import jakarta.ws.rs.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ma.benchmark.jersey.config.PersistenceConfig;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des catégories.
 */
public class CategoryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CategoryService.class);

    public List<CategoryDto> findAll(int page, int size) {
        try (EntityManager em = PersistenceConfig.getInstance().createEntityManager()) {
            TypedQuery<Category> query = em.createQuery(
                "SELECT c FROM Category c ORDER BY c.id",
                Category.class
            );
            query.setFirstResult(page * size);
            query.setMaxResults(size);

            return query
                .getResultList()
                .stream()
                .map(this::toDtoBasic)
                .collect(Collectors.toList());
        }
    }

    public CategoryDto findById(Long id, boolean withItems) {
        try (EntityManager em = PersistenceConfig.getInstance().createEntityManager()) {
            Category category = em.find(Category.class, id);
            if (category == null) {
                throw new NotFoundException("Category " + id + " not found");
            }
            if (withItems) {
                category.getItems().size(); // force fetch
                return toDtoFull(category);
            }
            return toDtoBasic(category);
        }
    }

    public CategoryDto create(CategoryDto dto) {
        EntityManager em = PersistenceConfig.getInstance().createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            Category category = new Category();
            category.setCode(dto.getCode());
            category.setName(dto.getName());
            em.persist(category);
            tx.commit();
            LOGGER.info("Category créée {}", category.getId());
            return toDtoBasic(category);
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public CategoryDto update(Long id, CategoryDto dto) {
        EntityManager em = PersistenceConfig.getInstance().createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            Category category = em.find(Category.class, id);
            if (category == null) {
                throw new NotFoundException("Category " + id + " not found");
            }
            category.setCode(dto.getCode());
            category.setName(dto.getName());
            tx.commit();
            LOGGER.info("Category mise à jour {}", id);
            return toDtoBasic(category);
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = PersistenceConfig.getInstance().createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            Category category = em.find(Category.class, id);
            if (category == null) {
                throw new NotFoundException("Category " + id + " not found");
            }
            em.remove(category);
            tx.commit();
            LOGGER.info("Category supprimée {}", id);
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<ItemDto> findItems(Long categoryId, int page, int size) {
        try (EntityManager em = PersistenceConfig.getInstance().createEntityManager()) {
            TypedQuery<Item> query = em.createQuery(
                "SELECT i FROM Item i WHERE i.category.id = :categoryId ORDER BY i.id",
                Item.class
            );
            query.setParameter("categoryId", categoryId);
            query.setFirstResult(page * size);
            query.setMaxResults(size);
            return query
                .getResultList()
                .stream()
                .map(this::toItemDto)
                .collect(Collectors.toList());
        }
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
        return CategoryDto.builder()
            .id(category.getId())
            .code(category.getCode())
            .name(category.getName())
            .updatedAt(category.getUpdatedAt())
            .items(
                category.getItems()
                    .stream()
                    .map(this::toItemDto)
                    .collect(Collectors.toList())
            )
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

