package com.samwel.srlis.workflow.controller;

import com.samwel.srlis.workflow.dto.junction.ServiceRoleDTO;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.workflow.service.ServiceRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Use RestController for API endpoints
@RequestMapping("/api/v1/workflows/service-roles")
@RequiredArgsConstructor
@Slf4j
public class ServiceRoleController {

    private final ServiceRoleService serviceRoleService;

    /**
     * POST /api/v1/workflows/service-roles : Creates a new M:M link. (Link operation)
     * Body: { "serviceId": 1, "roleId": 2 }
     */
    @PostMapping
    public ResponseEntity<ServiceRoleDTO> createLink(@RequestBody ServiceRoleDTO dto) {
        try {
            ServiceRoleDTO createdLink = serviceRoleService.createLink(dto.getServiceId(), dto.getRoleId());
            return new ResponseEntity<>(createdLink, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            log.error("Failed to create link: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * GET /api/v1/workflows/service-roles/service/{serviceId} : Retrieves all roles linked to a specific service.
     */
    @GetMapping("/service/{serviceId}")
    public ResponseEntity<List<ServiceRoleDTO>> getLinksByServiceId(@PathVariable("serviceId") Long serviceId) {
        try {
            List<ServiceRoleDTO> links = serviceRoleService.getLinksByServiceId(serviceId);
            return ResponseEntity.ok(links);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * DELETE /api/v1/workflows/service-roles : Deletes a specific link. (Unlink operation)
     */
    @DeleteMapping
    public ResponseEntity<Void> deleteLink(
            @RequestParam("serviceId") Long serviceId,
            @RequestParam("roleId") Long roleId) {

        try {
            serviceRoleService.deleteLink(serviceId, roleId);
            return ResponseEntity.noContent().build();
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
