package ma.benchmark.jersey.service;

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
 * Service métier pour la gestion des Items.
 */
public class ItemService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ItemService.class);

    public List<ItemDto> findAll(Integer categoryId, int page, int size) {
        try (EntityManager em = PersistenceConfig.getInstance().createEntityManager()) {
            String jpql = "SELECT i FROM Item i";
            if (categoryId != null) {
                jpql += " WHERE i.category.id = :categoryId";
            }
            jpql += " ORDER BY i.id";

            TypedQuery<Item> query = em.createQuery(jpql, Item.class);
            if (categoryId != null) {
                query.setParameter("categoryId", categoryId.longValue());
            }
            query.setFirstResult(page * size);
            query.setMaxResults(size);

            return query
                .getResultList()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        }
    }

    public ItemDto findById(Long id) {
        try (EntityManager em = PersistenceConfig.getInstance().createEntityManager()) {
            Item item = em.find(Item.class, id);
            if (item == null) {
                throw new NotFoundException("Item " + id + " not found");
            }
            return toDto(item);
        }
    }

    public ItemDto create(ItemDto dto) {
        EntityManager em = PersistenceConfig.getInstance().createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            Category category = em.find(Category.class, dto.getCategoryId());
            if (category == null) {
                throw new NotFoundException("Category " + dto.getCategoryId() + " not found");
            }

            Item item = new Item();
            item.setSku(dto.getSku());
            item.setName(dto.getName());
            item.setPrice(dto.getPrice());
            item.setStock(dto.getStock());
            item.setCategory(category);

            em.persist(item);
            tx.commit();
            LOGGER.info("Item créé {}", item.getId());
            return toDto(item);
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public ItemDto update(Long id, ItemDto dto) {
        EntityManager em = PersistenceConfig.getInstance().createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            Item item = em.find(Item.class, id);
            if (item == null) {
                throw new NotFoundException("Item " + id + " not found");
            }

            if (dto.getCategoryId() != null && !dto.getCategoryId().equals(item.getCategory().getId())) {
                Category newCategory = em.find(Category.class, dto.getCategoryId());
                if (newCategory == null) {
                    throw new NotFoundException("Category " + dto.getCategoryId() + " not found");
                }
                item.setCategory(newCategory);
            }

            item.setSku(dto.getSku());
            item.setName(dto.getName());
            item.setPrice(dto.getPrice());
            item.setStock(dto.getStock());
            tx.commit();
            LOGGER.info("Item mis à jour {}", id);
            return toDto(item);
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
            Item item = em.find(Item.class, id);
            if (item == null) {
                throw new NotFoundException("Item " + id + " not found");
            }
            em.remove(item);
            tx.commit();
            LOGGER.info("Item supprimé {}", id);
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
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

