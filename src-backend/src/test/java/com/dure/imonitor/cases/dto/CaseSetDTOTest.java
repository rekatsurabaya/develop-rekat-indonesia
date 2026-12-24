package com.dure.imonitor.cases.dto;

import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CaseSetDTOTest {

    @Test
    void testDefaultConstructorAndSetters() {
        CaseSetDTO dto = new CaseSetDTO();
        dto.setId(1L);
        dto.setCommunityId("COMM100");
        dto.setUserId(101L);
        dto.setServiceId(501L);
        dto.setServiceName("Health Service");
        dto.setLanguageId(2L);

        UserDetails userDetails = new UserDetails();
        dto.setUserDetails(userDetails);

        CaseStatus status = new CaseStatus();
        dto.setCaseStatus(status);

        dto.setCaseHistory(List.of(status));
        dto.setQuestionResponse(List.of(new QuestionResponse()));

        assertEquals(1L, dto.getId());
        assertEquals("COMM100", dto.getCommunityId());
        assertEquals(101L, dto.getUserId());
        assertEquals("Health Service", dto.getServiceName());
        assertNotNull(dto.getUserDetails());
        assertNotNull(dto.getCaseStatus());
    }

    @Test
    void testCaseReadByAdminDefaultValue() {
        CaseSetDTO dto = new CaseSetDTO();
        assertFalse(dto.getCaseReadByAdmin(), "Default value of caseReadByAdmin should be false");
    }

    @Test
    void testEqualsAndHashCode() {
        CaseSetDTO dto1 = new CaseSetDTO();
        dto1.setId(1L);
        dto1.setCommunityId("C001");
        dto1.setUserId(1L);
        dto1.setServiceId(101L);

        CaseSetDTO dto2 = new CaseSetDTO();
        dto2.setId(1L);
        dto2.setCommunityId("C001");
        dto2.setUserId(1L);
        dto2.setServiceId(101L);

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testToStringContainsValues() {
        CaseSetDTO dto = new CaseSetDTO();
        dto.setId(5L);
        dto.setCommunityId("COMM555");
        dto.setServiceName("Immunization");

        String str = dto.toString();
        assertTrue(str.contains("COMM555"));
        assertTrue(str.contains("Immunization"));
    }
}
