package com.samwel.srlis.core.service.impl;

import com.samwel.srlis.core.entity.projection.FormRepository;
import com.samwel.srlis.core.entity.publicly.Form;
import com.samwel.srlis.core.service.FormService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FormServiceImpl implements FormService {

    private final FormRepository formRepository;

    /**
     * PA-04: Returns only published forms (TC-PA04-01).
     * Both `query` and `category` are optional — pass null to omit each filter.
     */
    @Override
    public List<Form> findPublished(String query, String category) {
        String q   = (query    != null && !query.isBlank())    ? query.trim()    : null;
        String cat = (category != null && !category.isBlank()) ? category.trim() : null;
        return formRepository.findPublished(q, cat);
    }

    /** PA-04: Distinct category values for the filter tab row. */
    @Override
    public List<String> findAllCategories() {
        return formRepository.findAllCategories();
    }
}
