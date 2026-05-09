package com.samwel.srlis.core.entity.projection;

import com.samwel.srlis.core.entity.publicly.Form;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface FormRepository extends JpaRepository<Form, Long> {

    /**
     * PA-04: Published forms only — draft/unpublished excluded (TC-PA04-01).
     * Optional keyword search on title/description, optional category filter.
     */
    @Query("""
           SELECT f FROM Form f
           WHERE f.published = true
             AND (:category IS NULL OR f.category = :category)
             AND (:query    IS NULL
                  OR LOWER(f.title)       LIKE LOWER(CONCAT('%', :query, '%'))
                  OR LOWER(f.description) LIKE LOWER(CONCAT('%', :query, '%')))
           ORDER BY f.category ASC, f.title ASC
           """)
    List<Form> findPublished(@Param("query")    String query,
                             @Param("category") String category);

    /** Distinct categories for the tab filter. */
    @Query("SELECT DISTINCT f.category FROM Form f WHERE f.published = true ORDER BY f.category")
    List<String> findAllCategories();
}
