package com.samwel.srlis.core.entity.projection;

import com.samwel.srlis.core.entity.publicly.FaqItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FaqItemRepository extends JpaRepository<FaqItem, Long> {

    /**
     * PA-06: All active FAQ items ordered by category then display_order (TC-PA06-01).
     * Grouping into a Map is done in the service layer.
     */
    List<FaqItem> findByActiveTrueOrderByCategoryAscOrderAsc();
}
