package com.dure.imonitor.community.service.impl;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.core.dto.MailUtilityDTO;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.utils.SendGridMailUtility;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.repos.ServiceDependentQuestionsRepository;
import com.dure.imonitor.opendashboard.request.CountyOptionRequest;
import com.dure.imonitor.user.dto.MasterCommunityRoleDTO;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.service.RoleAuthorityService;

@Service
public class AutomatedRoleGenerationServiceIMPL {
    
    private static final Logger logger = LoggerFactory.getLogger(AutomatedRoleGenerationServiceIMPL.class);
    
    @Autowired
    private ServiceDependentQuestionsRepository serviceDependentQuestionsRepository;
    
    @Autowired
    private RoleAuthorityService roleAuthorityService;
    
    @Autowired
    private MasterCommunityRoleRepository masterCommunityRoleRepository;
    
    private static final int LANGUAGE_ID = 1;
    private static final int TARGET_QUESTION_ID = 1144;
    
	@Autowired
	private SendGridMailUtility sendgridMailUtility;
    
    /**
     * Generate and add automated roles for facilities based on service dependent questions
     * 
     * @param communityId The community ID
     * @param baseRoleDTO Base role configuration (will use this as template)
     * @param userDTO User performing the operation
     * @return List of created role DTOs
     */
    public List<MasterCommunityRoleDTO> generateAndAddAutomatedRoles(
            String communityId, 
            MasterCommunityRoleDTO baseRoleDTO, 
            UserDTO userDTO,
            String identifier) {
        
        logger.info("Starting automated role generation for communityId: {}", communityId);
        
        try {
            // Step 1: Fetch all service dependent questions for the target questionId
        	List<ServiceDependentQuestions> allQuestions  = new ArrayList<>();
			if (identifier.equalsIgnoreCase("subCounty")) {
				allQuestions =serviceDependentQuestionsRepository
					    .findByQuestionIdAndDependentSubQuestionId(TARGET_QUESTION_ID, 0);
			} else {
				allQuestions = serviceDependentQuestionsRepository
						.findByQuestionIdAndDependentSubQuestionIdNot(TARGET_QUESTION_ID, 0);
			}
            if (allQuestions == null || allQuestions.isEmpty()) {
                logger.warn("No service dependent questions found for questionId: {}", TARGET_QUESTION_ID);
                return Collections.emptyList();
            }
            
            // Step 2: Group questions by subQuestionId
            Map<Long, List<ServiceDependentQuestions>> groupedBySubQuestion = 
                allQuestions.stream()
                    .collect(Collectors.groupingBy(ServiceDependentQuestions::getSubQuestionId));
            
            logger.info("Found {} unique subQuestions to process", groupedBySubQuestion.size());
            
            Map<Long,String> roleCreated = new HashMap<>();
            // Step 3: Process each subQuestion group
            for (Map.Entry<Long, List<ServiceDependentQuestions>> entry : groupedBySubQuestion.entrySet()) {
                Long subQuestionId = entry.getKey();
                List<ServiceDependentQuestions> questionsInGroup = entry.getValue();
                
                logger.info("Processing subQuestionId: {} with {} documents", 
                    subQuestionId, questionsInGroup.size());
                
                // Step 4: Find the document with languageId = 1 for option mapping
                ServiceDependentQuestions primaryQuestion = questionsInGroup.stream()
                    .filter(q -> q.getLanguageId() == LANGUAGE_ID)
                    .findFirst()
                    .orElse(null);
                
                if (primaryQuestion == null) {
                    logger.warn("No document with languageId=1 found for subQuestionId: {}", subQuestionId);
                    continue;
                }
                
                // Step 5: Collect all _id values from this group
                Set<Long> questionIds = questionsInGroup.stream()
                    .map(ServiceDependentQuestions::getId)
                    .collect(Collectors.toSet());
                
                // Step 6: Get optionMap from primary question
                Map<String, String> optionMap = primaryQuestion.getOptionMap();
                
                if (optionMap == null || optionMap.isEmpty()) {
                    logger.warn("No optionMap found for subQuestionId: {}", subQuestionId);
                    continue;
                }
                
                // Step 7: Create a role for each option in the optionMap
                for (Map.Entry<String, String> optionEntry : optionMap.entrySet()) {
                    String optionKey = optionEntry.getKey();
                    String optionValue = optionEntry.getValue();
                    
                    String automatedRoleName = optionValue + "_Automated";
                    
                    // Check if role already exists
                    if (masterCommunityRoleRepository.existsByCommunityIdAndRoleNameAndMasterRoleType_RoleType(
                            communityId, automatedRoleName, baseRoleDTO.getRoleType().getRoleType())) {
                        logger.info("Role already exists: {}, skipping...", automatedRoleName);
                        continue;
                    }
                    
                    // Step 8: Create the role DTO
                    MasterCommunityRoleDTO newRoleDTO = createRoleDTO(
                        baseRoleDTO, 
                        automatedRoleName, 
                        questionIds, 
                        optionKey, 
                        optionValue,
                        identifier
                    );
                    
                    try {
                        // Step 9: Add the role using existing service
                        MasterCommunityRoleDTO createdRole = 
                            roleAuthorityService.addRole(newRoleDTO, userDTO);
                        
                        logger.info("Successfully created automated role: {}", automatedRoleName);
                        roleCreated.put(createdRole.getId(),automatedRoleName);
                    } catch (Exception e) {
                        logger.error("Failed to create role: {}", automatedRoleName, e);
                    }
                }
            }
            
            logger.info("Automated role generation completed. Created {} roles", roleCreated.size());
            sendRoleCreationReport(
            		roleCreated, 
                    communityId,
                    "ivan.rodriques@duretechnologies.com,anil.kumar@duretechnologies.com");
            return null;
            
        } catch (Exception e) {
            logger.error("Error during automated role generation", e);
            throw new InternalServerException("Failed to generate automated roles");
        }
    }
    
    /**
     * Create a role DTO based on the base template using existing request classes
     */
    private MasterCommunityRoleDTO createRoleDTO(
            MasterCommunityRoleDTO baseRoleDTO,
            String roleName,
            Set<Long> questionIds,
            String optionKey,
            String optionValue,
            String indicator) {
        
        MasterCommunityRoleDTO newRoleDTO = new MasterCommunityRoleDTO();
        
        // Copy base properties
        newRoleDTO.setCommunityId(baseRoleDTO.getCommunityId());
        newRoleDTO.setComponentList(baseRoleDTO.getComponentList());
        newRoleDTO.setRoleType(baseRoleDTO.getRoleType());
        newRoleDTO.setAdminRegRole(baseRoleDTO.getAdminRegRole());
        newRoleDTO.setLevelBased(baseRoleDTO.getLevelBased());
        newRoleDTO.setApplicantRegistrationRole(baseRoleDTO.getApplicantRegistrationRole());
        newRoleDTO.setCaseStatusFiltersforadmins(baseRoleDTO.getCaseStatusFiltersforadmins());
        newRoleDTO.setGeoLocationFilter(baseRoleDTO.getGeoLocationFilter());
        newRoleDTO.setCmsRoleSpecificFilters(baseRoleDTO.getCmsRoleSpecificFilters());
        
        // Set the automated role name
        newRoleDTO.setRoleName(roleName);
        
        // Create GlobalFilters for role specific filters
        GlobalFilters roleSpecificFilters = new GlobalFilters();
        
        // Copy existing filters from base if they exist
        if (baseRoleDTO.getRoleSpecificFilters() != null) {
            GlobalFilters baseFilters = baseRoleDTO.getRoleSpecificFilters();
            
            roleSpecificFilters.setDateFilter(baseFilters.getDateFilter());
            roleSpecificFilters.setRegistrationInfoFilter(baseFilters.getRegistrationInfoFilter());
            roleSpecificFilters.setServiceFilters(baseFilters.getServiceFilters());
            roleSpecificFilters.setSurveyFilters(baseFilters.getSurveyFilters());
            roleSpecificFilters.setCaseStatusFilter(baseFilters.getCaseStatusFilter());
            roleSpecificFilters.setNearmeFilters(baseFilters.getNearmeFilters());
            roleSpecificFilters.setLocationFilters(baseFilters.getLocationFilters());
            roleSpecificFilters.setGeoLocationFilter(baseFilters.getGeoLocationFilter());
            roleSpecificFilters.setUserRegistrationFilterData(baseFilters.getUserRegistrationFilterData());
            roleSpecificFilters.setDataSourceFilter(baseFilters.getDataSourceFilter());
            roleSpecificFilters.setAssistedModelFlag(baseFilters.getAssistedModelFlag());
            roleSpecificFilters.setIsIndexUser(baseFilters.getIsIndexUser());
            roleSpecificFilters.setServiceIds(baseFilters.getServiceIds());
            roleSpecificFilters.setSurveyIds(baseFilters.getSurveyIds());
            roleSpecificFilters.setCommonQuestionFliter(baseFilters.getCommonQuestionFliter());
            roleSpecificFilters.setLevelBased(baseFilters.getLevelBased());
            roleSpecificFilters.setCaseStatusFiltersforadmins(baseFilters.getCaseStatusFiltersforadmins());
            roleSpecificFilters.setQuestionId(baseFilters.getQuestionId());
            roleSpecificFilters.setDistrictFilter(baseFilters.getDistrictFilter());
            roleSpecificFilters.setDistrictValue(baseFilters.getDistrictValue());
            roleSpecificFilters.setDepQuestionId(baseFilters.getDepQuestionId());
            roleSpecificFilters.setHealthFacilityFilter(baseFilters.getHealthFacilityFilter());
            roleSpecificFilters.setHealthFacilityValue(baseFilters.getHealthFacilityValue());
            
            // Copy serviceFilterforFacility if exists
            if (baseFilters.getServiceFilterforFacility() != null) {
                Map<String, CountyOptionRequest> serviceFilterMap = 
                    new HashMap<>(baseFilters.getServiceFilterforFacility());
                roleSpecificFilters.setServiceFilterforFacility(serviceFilterMap);
            }
        }
        
        // Create or update the facility filter using CountyOptionRequest
        if (roleSpecificFilters.getServiceFilterforFacility() == null) {
            roleSpecificFilters.setServiceFilterforFacility(new HashMap<>());
        }
        
        // Create the facility filter using CountyOptionRequest
        CountyOptionRequest facilityFilter = new CountyOptionRequest();
        facilityFilter.setCommunityId(baseRoleDTO.getCommunityId());
        facilityFilter.setLanguageId(1L);
        facilityFilter.setFromRegistration(Boolean.FALSE);
        facilityFilter.setQuestionIds(questionIds);
        facilityFilter.setSelectedOption(new HashSet<>(Arrays.asList(optionKey)));
        
        // Create selected values - using a Map to represent the value object
        Map<String, Object> selectedValueMap = new HashMap<>();
        selectedValueMap.put("value", optionKey);
        selectedValueMap.put("label", optionValue + "_Automated");
        selectedValueMap.put("questionIdForFilter", new ArrayList<>(questionIds));
        
        Set<Object> selectedValues = new HashSet<>();
        selectedValues.add(selectedValueMap);
        facilityFilter.setSelectedValues(selectedValues);
        
        // Add to the filter map with key "facility"
        if(indicator.equalsIgnoreCase("subCounty"))
        	roleSpecificFilters.getServiceFilterforFacility().put("subCounty", facilityFilter);
        else
        	roleSpecificFilters.getServiceFilterforFacility().put("facility", facilityFilter);
        
        newRoleDTO.setRoleSpecificFilters(roleSpecificFilters);
        
        return newRoleDTO;
    }
    
    /**
     * Generate roles for a specific subQuestion only
     */
    public List<MasterCommunityRoleDTO> generateRolesForSubQuestion(
            String communityId,
            Long subQuestionId,
            MasterCommunityRoleDTO baseRoleDTO,
            UserDTO userDTO,
            String identifier) {
        
        logger.info("Generating roles for specific subQuestionId: {}", subQuestionId);
        
        List<ServiceDependentQuestions> questions = 
            serviceDependentQuestionsRepository.findByQuestionIdAndSubQuestionId(
                TARGET_QUESTION_ID, subQuestionId);
        
        if (questions == null || questions.isEmpty()) {
            logger.warn("No questions found for subQuestionId: {}", subQuestionId);
            return Collections.emptyList();
        }
        
        ServiceDependentQuestions primaryQuestion = questions.stream()
            .filter(q -> q.getLanguageId() == LANGUAGE_ID)
            .findFirst()
            .orElse(null);
        
        if (primaryQuestion == null) {
            logger.warn("No primary question with languageId=1 found");
            return Collections.emptyList();
        }
        
        Set<Long> questionIds = questions.stream()
            .map(ServiceDependentQuestions::getId)
            .collect(Collectors.toSet());
        
        List<MasterCommunityRoleDTO> createdRoles = new ArrayList<>();
        Map<String, String> optionMap = primaryQuestion.getOptionMap();
        
        if (optionMap == null || optionMap.isEmpty()) {
            logger.warn("No optionMap found for subQuestionId: {}", subQuestionId);
            return Collections.emptyList();
        }
        
        for (Map.Entry<String, String> entry : optionMap.entrySet()) {
            String automatedRoleName = entry.getValue() + "_Automated";
            
            if (!masterCommunityRoleRepository.existsByCommunityIdAndRoleNameAndMasterRoleType_RoleType(
                    communityId, automatedRoleName, baseRoleDTO.getRoleType().getRoleType())) {
                
                MasterCommunityRoleDTO newRoleDTO = createRoleDTO(
                    baseRoleDTO, automatedRoleName, questionIds, 
                    entry.getKey(), entry.getValue(),identifier
                );
                
                try {
                    MasterCommunityRoleDTO createdRole = 
                        roleAuthorityService.addRole(newRoleDTO, userDTO);
                    createdRoles.add(createdRole);
                    logger.info("Created role: {}", automatedRoleName);
                } catch (Exception e) {
                    logger.error("Failed to create role: {}", automatedRoleName, e);
                }
            } else {
                logger.info("Role already exists: {}, skipping...", automatedRoleName);
            }
        }
        
        logger.info("Generated {} roles for subQuestionId: {}", createdRoles.size(), subQuestionId);
        return createdRoles;
    }
    
    /**
     * Generate roles only for specific facilities (by option keys)
     */
    public List<MasterCommunityRoleDTO> generateRolesForSpecificFacilities(
            String communityId,
            Long subQuestionId,
            List<String> optionKeys,
            MasterCommunityRoleDTO baseRoleDTO,
            UserDTO userDTO,
            String identifier) {
        
        logger.info("Generating roles for specific facilities. SubQuestionId: {}, OptionKeys: {}", 
            subQuestionId, optionKeys);
        
        List<ServiceDependentQuestions> questions = 
            serviceDependentQuestionsRepository.findByQuestionIdAndSubQuestionId(
                TARGET_QUESTION_ID, subQuestionId);
        
        if (questions == null || questions.isEmpty()) {
            logger.warn("No questions found for subQuestionId: {}", subQuestionId);
            return Collections.emptyList();
        }
        
        ServiceDependentQuestions primaryQuestion = questions.stream()
            .filter(q -> q.getLanguageId() == LANGUAGE_ID)
            .findFirst()
            .orElse(null);
        
        if (primaryQuestion == null) {
            logger.warn("No primary question with languageId=1 found");
            return Collections.emptyList();
        }
        
        Set<Long> questionIds = questions.stream()
            .map(ServiceDependentQuestions::getId)
            .collect(Collectors.toSet());
        
        List<MasterCommunityRoleDTO> createdRoles = new ArrayList<>();
        Map<String, String> optionMap = primaryQuestion.getOptionMap();
        
        // Filter only the requested option keys
        for (String optionKey : optionKeys) {
            if (!optionMap.containsKey(optionKey)) {
                logger.warn("OptionKey {} not found in optionMap", optionKey);
                continue;
            }
            
            String optionValue = optionMap.get(optionKey);
            String automatedRoleName = optionValue + "_Automated";
            
            if (!masterCommunityRoleRepository.existsByCommunityIdAndRoleNameAndMasterRoleType_RoleType(
                    communityId, automatedRoleName, baseRoleDTO.getRoleType().getRoleType())) {
                
                MasterCommunityRoleDTO newRoleDTO = createRoleDTO(
                    baseRoleDTO, automatedRoleName, questionIds, optionKey, optionValue,identifier
                );
                
                try {
                    MasterCommunityRoleDTO createdRole = 
                        roleAuthorityService.addRole(newRoleDTO, userDTO);
                    createdRoles.add(createdRole);
                    logger.info("Created role: {}", automatedRoleName);
                } catch (Exception e) {
                    logger.error("Failed to create role: {}", automatedRoleName, e);
                }
            } else {
                logger.info("Role already exists: {}, skipping...", automatedRoleName);
            }
        }
        
        return createdRoles;
    }
    
    
    
    
    private void sendRoleCreationReport(
    		 Map<Long,String> roleCreated, 
            String communityId,
            String emailRecipients) {
        
        try {
            logger.info("Sending role creation report to: {}", emailRecipients);
            
            
            StringBuilder bodyBuilder = new StringBuilder();
            
            // Email Header
            bodyBuilder.append("<div style='font-family: Arial, sans-serif;'>");
            bodyBuilder.append("<h2 style='color: #2c3e50;'>Automated Role Generation Report</h2>");
            
            bodyBuilder.append("<p><b>Community ID:</b> ").append(communityId).append("</p>");
            
            // Summary Statistics
            
            bodyBuilder.append("<div style='background-color: #f8f9fa; padding: 15px; margin: 20px 0; border-radius: 5px;'>");
            bodyBuilder.append("<h3 style='margin-top: 0;'>Summary</h3>");
            bodyBuilder.append("</div>");
            
            // Detailed Table
            bodyBuilder.append("<h3>Detailed Results</h3>");
            bodyBuilder.append("<table border='1' cellpadding='8' cellspacing='0' style='border-collapse: collapse; width: 100%;'>");
            
            // Table Header
            bodyBuilder.append("<tr style='background-color:#2c3e50; color: white;'>")
                .append("<th>S.No</th>")
                .append("<th>Sub-County / Facility Name</th>")
                .append("<th>Role Name</th>")
                .append("<th>Role ID</th>")
                .append("</tr>");
            
            // Table Rows
            int serialNo = 1;
            for (Map.Entry<Long, String> entry : roleCreated.entrySet())  {
                String rowColor = "#d4edda";
                
                bodyBuilder.append("<tr style='background-color:").append(rowColor).append(";'>")
                    .append("<td>").append(serialNo++).append("</td>")
                    .append("<td>").append(entry.getValue().split("_")[0]).append("</td>")
                    .append("<td><b>").append(entry.getValue()).append("</b></td>")
                    .append("<td>").append(entry.getKey()).append("</td>")
                    .append("</tr>");
            }
            
            bodyBuilder.append("</table>");
           
            
            // Footer
            bodyBuilder.append("<div style='margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd;'>");
            bodyBuilder.append("<p style='color: #6c757d; font-size: 12px;'>");
            bodyBuilder.append("This is an automated email. Please do not reply directly to this message.");
            bodyBuilder.append("</p>");
            bodyBuilder.append("</div>");
            
            bodyBuilder.append("</div>");
            
            // Send Email
            String mailFrom = "imonitor@duretechnologies.com";
            
            MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(
                mailFrom,
                emailRecipients,
                null,
                "Automated Role Generation Report - " + communityId,
                bodyBuilder.toString()
            );
            
            sendgridMailUtility.sendEmail(mailUtilityDTO);
            logger.info("Role creation report email sent successfully");
            
        } catch (Exception e) {
            logger.error("Failed to send role creation report email", e);
        }
    }
}

