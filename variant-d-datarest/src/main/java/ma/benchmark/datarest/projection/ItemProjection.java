package ma.benchmark.datarest.projection;

import com.example.common.entity.Item;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.rest.core.config.Projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Projection(name = "itemSummary", types = Item.class)
public interface ItemProjection {

    Long getId();

    String getSku();

    String getName();

    BigDecimal getPrice();

    Integer getStock();

    LocalDateTime getUpdatedAt();

    @Value("#{target.category == null ? null : target.category.id}")
    Long getCategoryId();

    @Value("#{target.category == null ? null : target.category.code}")
    String getCategoryCode();
}

