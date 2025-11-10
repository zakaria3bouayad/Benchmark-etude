package ma.benchmark.springmvc.repository;

import com.example.common.entity.Category;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @EntityGraph(attributePaths = "items")
    Optional<Category> findWithItemsById(Long id);
}

