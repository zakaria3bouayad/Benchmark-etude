package ma.benchmark.datarest.repository;

import com.example.common.entity.Category;
import ma.benchmark.datarest.projection.CategoryProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;

@CrossOrigin
@RepositoryRestResource(
        collectionResourceRel = "categories",
        path = "categories",
        excerptProjection = CategoryProjection.class
)
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<CategoryProjection> findByNameContainingIgnoreCase(@Param("name") String name);
}

