package com.dure.imonitor.cases.dto;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticCaseSetServiceDTOTest {

    @Test
    void testConstructorInitialization() {
        Date createdDate = new Date();
        Date modifiedDate = new Date();

        AnalyticCaseSetServiceDTO dto = new AnalyticCaseSetServiceDTO(
                100L, "COMM_100", 1L, 50L,
                "Health Checkup", 2, "Open",
                200L, createdDate, modifiedDate,
                "system", "admin"
        );

        assertEquals(100L, dto.getId());
        assertEquals("COMM_100", dto.getCommunityId());
        assertEquals(1L, dto.getLanguageId());
        assertEquals(50L, dto.getServiceId());
        assertEquals("Health Checkup", dto.getServiceName());
        assertEquals(2, dto.getCaseStatusId());
        assertEquals("Open", dto.getCaseStatus());
        assertEquals(200L, dto.getCount());
        assertEquals(createdDate, dto.getCreatedDate());
        assertEquals(modifiedDate, dto.getLastModifiedDate());
        assertEquals("system", dto.getCreatedBy());
        assertEquals("admin", dto.getLastModifiedBy());
    }

    @Test
    void testEqualsAndHashCode() {
        AnalyticCaseSetServiceDTO dto1 = new AnalyticCaseSetServiceDTO(
                1L, "COMM", 1L, 2L,
                "Test", 1, "Pending",
                10L, new Date(), new Date(), "creator", "modifier");

        AnalyticCaseSetServiceDTO dto2 = new AnalyticCaseSetServiceDTO(
                1L, "COMM", 1L, 2L,
                "Test", 1, "Pending",
                10L, dto1.getCreatedDate(), dto1.getLastModifiedDate(), "creator", "modifier");

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testToString() {
        AnalyticCaseSetServiceDTO dto = new AnalyticCaseSetServiceDTO(
                5L, "C001", 1L, 10L,
                "Service", 0, "New",
                99L, new Date(), new Date(), "x", "y");

        String str = dto.toString();
        assertTrue(str.contains("5"));
        assertTrue(str.contains("C001"));
        assertTrue(str.contains("Service"));
    }
}
