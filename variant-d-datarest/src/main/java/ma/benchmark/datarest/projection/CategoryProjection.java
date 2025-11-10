package ma.benchmark.datarest.projection;

import com.example.common.entity.Category;
import org.springframework.data.rest.core.config.Projection;

import java.time.LocalDateTime;

@Projection(name = "categorySummary", types = Category.class)
public interface CategoryProjection {

    Long getId();

    String getCode();

    String getName();

    LocalDateTime getUpdatedAt();
}

