package com.samwel.srlis.core.service.impl;

import com.samwel.srlis.core.entity.projection.FaqItemRepository;
import com.samwel.srlis.core.entity.publicly.FaqItem;
import com.samwel.srlis.core.service.FaqService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class FaqServiceImpl implements FaqService {

    private final FaqItemRepository faqItemRepository;

    /**
     * PA-06: Active FAQ items grouped by category, each group sorted by displayOrder (TC-PA06-01).
     * A LinkedHashMap is used so the template iterates categories in insertion order
     * (i.e. the order they first appear when sorted by category name).
     */
    @Override
    public Map<String, List<FaqItem>> findGroupedByCategory() {
        List<FaqItem> items = faqItemRepository
                .findByActiveTrueOrderByCategoryAscOrderAsc();

        return items.stream()
                .collect(Collectors.groupingBy(
                        FaqItem::getCategory,
                        LinkedHashMap::new,          // preserves category order
                        Collectors.toList()
                ));
    }
}
