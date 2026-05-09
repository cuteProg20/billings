package com.samwel.srlis.core.service;


import com.samwel.srlis.core.entity.publicly.FaqItem;

import java.util.List;
import java.util.Map;

public interface FaqService {

    /**
     * PA-06: FAQ items grouped by category, each group ordered by displayOrder (TC-PA06-01).
     * Returns a LinkedHashMap so insertion order (by category) is preserved for the template.
     */
    Map<String, List<FaqItem>> findGroupedByCategory();
}
