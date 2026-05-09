package com.samwel.srlis.core.service;

import com.samwel.srlis.core.entity.publicly.Form;

import java.util.List;

public interface FormService {

    /** PA-04: Published forms with optional keyword search and category filter. */
    List<Form> findPublished(String query, String category);

    /** PA-04: Distinct category values for the filter tab row. */
    List<String> findAllCategories();
}
