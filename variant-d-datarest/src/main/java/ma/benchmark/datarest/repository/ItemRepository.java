package ma.benchmark.datarest.repository;

import com.example.common.entity.Item;
import ma.benchmark.datarest.projection.ItemProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;

@CrossOrigin
@RepositoryRestResource(
        collectionResourceRel = "items",
        path = "items",
        excerptProjection = ItemProjection.class
)
public interface ItemRepository extends JpaRepository<Item, Long> {

    List<ItemProjection> findByCategory_Id(@Param("categoryId") Long categoryId);

    List<ItemProjection> findBySkuContainingIgnoreCase(@Param("sku") String sku);
}

