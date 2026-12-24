package com.dure.imonitor.cases.dto;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class AnalyticCaseSetServiceDateWiseDTOTest {

    @Test
    void testNoArgsConstructorAndSetters() {
        AnalyticCaseSetServiceDateWiseDTO dto = new AnalyticCaseSetServiceDateWiseDTO();
        dto.setId(1L);
        dto.setCommunityId("COMM_01");
        dto.setLanguageId(101L);
        dto.setCaseStatusId(2);
        dto.setCaseStatus("Open");
        dto.setTotalCount(5L);

        assertEquals(1L, dto.getId());
        assertEquals("COMM_01", dto.getCommunityId());
        assertEquals(101L, dto.getLanguageId());
        assertEquals(2, dto.getCaseStatusId());
        assertEquals("Open", dto.getCaseStatus());
        assertEquals(5L, dto.getTotalCount());
    }

    @Test
    void testAllArgsConstructor() {
        Date createdDate = new Date();
        Date modifiedDate = new Date();
        AnalyticCaseSetServiceDateWiseDTO dto = new AnalyticCaseSetServiceDateWiseDTO(
                2L, "COMM_02", 202L, 3, "Closed", 10L,
                createdDate, modifiedDate, "admin", "editor"
        );

        assertEquals(2L, dto.getId());
        assertEquals("COMM_02", dto.getCommunityId());
        assertEquals(202L, dto.getLanguageId());
        assertEquals(3, dto.getCaseStatusId());
        assertEquals("Closed", dto.getCaseStatus());
        assertEquals(10L, dto.getTotalCount());
        assertEquals(createdDate, dto.getCreatedDate());
        assertEquals(modifiedDate, dto.getLastModifiedDate());
        assertEquals("admin", dto.getCreatedBy());
        assertEquals("editor", dto.getLastModifiedBy());
    }

    @Test
    void testEqualsAndHashCode() {
        AnalyticCaseSetServiceDateWiseDTO dto1 = new AnalyticCaseSetServiceDateWiseDTO();
        dto1.setId(1L);
        dto1.setCommunityId("COMM");

        AnalyticCaseSetServiceDateWiseDTO dto2 = new AnalyticCaseSetServiceDateWiseDTO();
        dto2.setId(1L);
        dto2.setCommunityId("COMM");

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testToString() {
        AnalyticCaseSetServiceDateWiseDTO dto = new AnalyticCaseSetServiceDateWiseDTO();
        dto.setId(10L);
        dto.setCaseStatus("Resolved");

        String str = dto.toString();
        assertTrue(str.contains("10"));
        assertTrue(str.contains("Resolved"));
    }
}
