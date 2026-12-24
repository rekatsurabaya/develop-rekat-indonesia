package com.dure.imonitor.cases.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dure.imonitor.cases.pojo.CaseStatusDetails;

public class WorkflowCommunityCaseStatusDTOTest {

    @Test
    void testConstructorAndGetters() {
        List<CaseStatusDetails> caseStatusList = new ArrayList<>();
        caseStatusList.add(new CaseStatusDetails(/* initialize as needed */));

        Date createdDate = new Date();
        Date lastModifiedDate = new Date();

        WorkflowCommunityCaseStatusDTO dto = new WorkflowCommunityCaseStatusDTO(
            1L,
            "community123",
            5,
            "Open",
            caseStatusList,
            createdDate,
            lastModifiedDate,
            "creator",
            "modifier"
        );

        assertEquals(1L, dto.getId());
        assertEquals("community123", dto.getCommunityId());
        assertEquals(5, dto.getCaseStatusId());
        assertEquals("Open", dto.getCaseStatus());
        assertEquals(caseStatusList, dto.getCaseStatusList());
        assertEquals(createdDate, dto.getCreatedDate());
        assertEquals(lastModifiedDate, dto.getLastModifiedDate());
        assertEquals("creator", dto.getCreatedBy());
        assertEquals("modifier", dto.getLastModifiedBy());
    }

    @Test
    void testSetters() {
        WorkflowCommunityCaseStatusDTO dto = new WorkflowCommunityCaseStatusDTO(
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );

        List<CaseStatusDetails> caseStatusList = new ArrayList<>();
        dto.setId(2L);
        dto.setCommunityId("comm456");
        dto.setCaseStatusId(10);
        dto.setCaseStatus("Closed");
        dto.setCaseStatusList(caseStatusList);
        Date now = new Date();
        dto.setCreatedDate(now);
        dto.setLastModifiedDate(now);
        dto.setCreatedBy("admin");
        dto.setLastModifiedBy("admin2");

        assertEquals(2L, dto.getId());
        assertEquals("comm456", dto.getCommunityId());
        assertEquals(10, dto.getCaseStatusId());
        assertEquals("Closed", dto.getCaseStatus());
        assertEquals(caseStatusList, dto.getCaseStatusList());
        assertEquals(now, dto.getCreatedDate());
        assertEquals(now, dto.getLastModifiedDate());
        assertEquals("admin", dto.getCreatedBy());
        assertEquals("admin2", dto.getLastModifiedBy());
    }
}

