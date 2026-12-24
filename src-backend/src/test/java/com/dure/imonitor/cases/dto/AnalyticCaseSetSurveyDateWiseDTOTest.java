package com.dure.imonitor.cases.dto;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticCaseSetSurveyDateWiseDTOTest {

    @Test
    void testNoArgsConstructorAndSetters() {
        AnalyticCaseSetSurveyDateWiseDTO dto = new AnalyticCaseSetSurveyDateWiseDTO();
        dto.setId(1L);
        dto.setCommunityId("COMM001");
        dto.setLanguageId(2L);
        dto.setSubmissionTypeId(3L);
        dto.setSubmissionType("Baseline");
        dto.setTotalCount(100L);

        assertEquals(1L, dto.getId());
        assertEquals("COMM001", dto.getCommunityId());
        assertEquals(2L, dto.getLanguageId());
        assertEquals(3L, dto.getSubmissionTypeId());
        assertEquals("Baseline", dto.getSubmissionType());
        assertEquals(100L, dto.getTotalCount());
    }

    @Test
    void testAllArgsConstructor() {
        AnalyticCaseSetSurveyDateWiseDTO dto = new AnalyticCaseSetSurveyDateWiseDTO(
                1L, "COMM002", 2L, 3L, "Follow-up", 200L
        );

        assertEquals("COMM002", dto.getCommunityId());
        assertEquals("Follow-up", dto.getSubmissionType());
    }

    @Test
    void testCustomConstructorWithBaseFields() {
        Date created = new Date();
        Date modified = new Date();
        AnalyticCaseSetSurveyDateWiseDTO dto = new AnalyticCaseSetSurveyDateWiseDTO(
                1L, "COMM003", 2L, 3L, "Endline", 300L,
                created, modified, "admin", "editor"
        );

        assertEquals("Endline", dto.getSubmissionType());
        assertEquals("admin", dto.getCreatedBy());
        assertEquals("editor", dto.getLastModifiedBy());
        assertEquals(created, dto.getCreatedDate());
    }

    @Test
    void testEqualsAndHashCode() {
        AnalyticCaseSetSurveyDateWiseDTO dto1 = new AnalyticCaseSetSurveyDateWiseDTO(
                1L, "COMM004", 2L, 3L, "Intervention", 150L
        );
        AnalyticCaseSetSurveyDateWiseDTO dto2 = new AnalyticCaseSetSurveyDateWiseDTO(
                1L, "COMM004", 2L, 3L, "Intervention", 150L
        );

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testToStringContainsValues() {
        AnalyticCaseSetSurveyDateWiseDTO dto = new AnalyticCaseSetSurveyDateWiseDTO(
                1L, "COMM005", 2L, 3L, "Quick Survey", 99L
        );

        String str = dto.toString();
        assertTrue(str.contains("COMM005"));
        assertTrue(str.contains("Quick Survey"));
    }
}
