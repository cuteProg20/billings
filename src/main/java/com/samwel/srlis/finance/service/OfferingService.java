package com.samwel.srlis.finance.service;

import com.samwel.srlis.finance.dto.OfferingDTO;
import java.util.List;

public interface OfferingService {
    OfferingDTO createOffering(OfferingDTO offeringDTO);
    List<OfferingDTO> findAllOfferings();
    OfferingDTO getOfferingById(Long offeringId);
}