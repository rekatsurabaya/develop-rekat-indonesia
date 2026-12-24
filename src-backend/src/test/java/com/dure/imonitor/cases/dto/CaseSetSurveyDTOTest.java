package com.dure.imonitor.cases.dto;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CaseSetSurveyDTOTest {

    @Test
    void testAllConstructorsAndFields() {
        Long id = 1L;
        String communityId = "community123";
        Long languageId = 1L;
        Long userId = 2L;
        String socialUID = "social123";
        Long surveyId = 3L;
        String surveyName = "Survey X";
        Long sectionId = 4L;
        Long submissionTypeId = 5L;
        String submissionType = "Manual";
        UserDetails userDetails = new UserDetails();
        List<QuestionResponse> questionResponse = new ArrayList<>();
        Date offlineDate = new Date();
        String snatchbotUserId = "snatch123";
        String channelType = "App";
        LinkedList<Long> sectionIds = new LinkedList<>(Arrays.asList(1L, 2L));
        List<LinkedList<QuestionResponse>> questionResponses = new ArrayList<>();
        Long healthWorkerId = 6L;
        Long sectionRefId = 10L;
        LocationDetails locationDetails = new LocationDetails();
        String surveyStatus = "COMPLETED";
        LinkedList<Long> surveyPrimaryIds = new LinkedList<>(Arrays.asList(101L, 102L));
        String healthWorkerUserName = "hwUser";

        Date createdDate = new Date();
        Date lastModifiedDate = new Date();
        String createdBy = "admin";
        String lastModifiedBy = "editor";

        // Constructor 1
        CaseSetSurveyDTO dto1 = new CaseSetSurveyDTO(id, communityId, languageId, userId, surveyId, surveyName,
                sectionId, submissionTypeId, submissionType, userDetails, questionResponse,
                offlineDate, snatchbotUserId, sectionIds, questionResponses, healthWorkerId, locationDetails,
                createdDate, lastModifiedDate, createdBy, lastModifiedBy);

        assertEquals(id, dto1.getId());
        assertEquals(communityId, dto1.getCommunityId());

        // Constructor 2
        CaseSetSurveyDTO dto2 = new CaseSetSurveyDTO(id, communityId, languageId, userId, surveyId, surveyName,
                sectionId, submissionTypeId, submissionType, userDetails, questionResponse, offlineDate,
                snatchbotUserId, createdDate, lastModifiedDate, createdBy, lastModifiedBy, channelType, sectionIds,
                questionResponses, healthWorkerId, locationDetails);

        assertEquals(channelType, dto2.getChannelType());
        assertEquals(sectionIds, dto2.getSectionIds());

        // Constructor 3
        CaseSetSurveyDTO dto3 = new CaseSetSurveyDTO(id, communityId, languageId, userId, surveyId, surveyName,
                sectionId, submissionTypeId, submissionType, userDetails, questionResponse, offlineDate,
                snatchbotUserId, createdDate, lastModifiedDate, createdBy, lastModifiedBy, channelType,
                sectionIds, questionResponses, healthWorkerId, sectionRefId, locationDetails, surveyStatus,
                surveyPrimaryIds);

        assertEquals(sectionRefId, dto3.getSectionRefId());
        assertEquals(surveyStatus, dto3.getSurveyStatus());

        // Constructor 4
        CaseSetSurveyDTO dto4 = new CaseSetSurveyDTO(id, communityId, languageId, userId, surveyId, surveyName,
                sectionId, submissionTypeId, submissionType, userDetails, questionResponse, offlineDate,
                snatchbotUserId, createdDate, lastModifiedDate, createdBy, lastModifiedBy, channelType,
                sectionIds, questionResponses, healthWorkerId, sectionRefId, locationDetails, surveyStatus,
                surveyPrimaryIds, healthWorkerUserName);

        assertEquals(healthWorkerUserName, dto4.getHealthWorkerUserName());
    }

    @Test
    void testNoArgsConstructorAndSetters() {
        CaseSetSurveyDTO dto = new CaseSetSurveyDTO();
        dto.setId(10L);
        dto.setCommunityId("testCommunity");
        dto.setLanguageId(2L);
        dto.setUserId(3L);
        dto.setSurveyName("Test Survey");

        assertEquals(10L, dto.getId());
        assertEquals("testCommunity", dto.getCommunityId());
        assertEquals("Test Survey", dto.getSurveyName());
    }

    @Test
    void testEqualsAndHashCode() {
        CaseSetSurveyDTO dto1 = new CaseSetSurveyDTO();
        CaseSetSurveyDTO dto2 = new CaseSetSurveyDTO();

        dto1.setId(1L);
        dto2.setId(1L);

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testToString() {
        CaseSetSurveyDTO dto = new CaseSetSurveyDTO();
        dto.setId(100L);
        dto.setSurveyName("Health Survey");
        String result = dto.toString();
        assertTrue(result.contains("100"));
        assertTrue(result.contains("Health Survey"));
    }
}
