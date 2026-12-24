package com.dure.imonitor.community.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.user.dto.MasterCommunityRoleDTO;

@RestController
@RequestMapping("/api/roles")
public class RoleGenerationController {
    
    @Autowired
    private AutomatedRoleGenerationServiceIMPL automatedRoleService;
    
    // Generate all automated roles
    @PostMapping("/generate-automated")
    public ResponseEntity<List<MasterCommunityRoleDTO>> generateAutomatedRoles(
            @RequestBody MasterCommunityRoleDTO baseRoleTemplate,
            @RequestParam String communityId,
            @RequestParam String identifier) {
         // Your method to get current user
        
        List<MasterCommunityRoleDTO> createdRoles = 
            automatedRoleService.generateAndAddAutomatedRoles(
                communityId, 
                baseRoleTemplate, 
                null,
                identifier
            );
        
        return ResponseEntity.ok(createdRoles);
    }
}
