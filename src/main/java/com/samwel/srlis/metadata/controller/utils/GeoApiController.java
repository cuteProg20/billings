package com.samwel.srlis.metadata.controller.utils;

import com.samwel.srlis.metadata.dto.DistrictDTO;
import com.samwel.srlis.metadata.dto.CouncilDTO;
import com.samwel.srlis.metadata.dto.StreetDTO;
import com.samwel.srlis.metadata.dto.WardDTO;
import com.samwel.srlis.metadata.service.DistrictService; // Assumed injection
import com.samwel.srlis.metadata.service.CouncilService; // Assumed injection
import com.samwel.srlis.metadata.service.StreetService;
import com.samwel.srlis.metadata.service.WardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class GeoApiController {

    private final DistrictService districtService;
    private final CouncilService councilService;
    private final WardService  wardService;
    private final StreetService  streetService;

    /**
     * API 1: Fetches Districts filtered by Region ID.
     * Maps to: /api/districts/by-region/{regionId}
     */
    @GetMapping("/api/districts/by-region/{regionId}")
    public List<DistrictDTO> getDistrictsByRegion(@PathVariable Long regionId) {
        if (regionId == null) {
            return List.of();
        }
        // Calls the service method to fetch data
        return districtService.findByRegionId(regionId);
    }

    /**
     * API 2: Fetches Councils filtered by District ID.
     * Maps to: /api/councils/by-district/{districtId}
     */
    @GetMapping("/api/councils/by-district/{districtId}")
    public List<CouncilDTO> getCouncilsByDistrict(@PathVariable Long districtId) {
        if (districtId == null) {
            return List.of();
        }
        // Calls the service method to fetch data
        return councilService.findByDistrictId(districtId);
    }

    @GetMapping("/api/wards/by-council/{councilId}")
    public List<WardDTO> getWardsByCouncil(@PathVariable Long councilId) {
        if (councilId == null) {
            return List.of();
        }
        // Calls the service method to fetch data
        return wardService.getWardsByCouncilId(councilId);
    }

    @GetMapping("/api/streets/by-ward/{wardId}")
    public List<StreetDTO> getStreetsByWard(@PathVariable Long wardId) {
        if (wardId == null) {
            return List.of();
        }
        // Calls the service method to fetch data
        return streetService.getStreetsByWardId(wardId);
    }
}