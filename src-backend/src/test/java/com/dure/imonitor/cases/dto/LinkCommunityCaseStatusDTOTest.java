package com.dure.imonitor.cases.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Date;

import org.junit.jupiter.api.Test;

public class LinkCommunityCaseStatusDTOTest {

    @Test
    void testConstructorAndGetters() {
        Long id = 123L;
        String communityId = "comm-001";
        Integer caseStatusId = 5;
        String caseStatus = "Open";
        Date createdDate = new Date();
        Date lastModifiedDate = new Date();
        String createdBy = "creator";
        String lastModifiedBy = "modifier";

        LinkCommunityCaseStatusDTO dto = new LinkCommunityCaseStatusDTO(
                id, communityId, caseStatusId, caseStatus, createdDate, lastModifiedDate, createdBy, lastModifiedBy
        );

        assertEquals(id, dto.getId());
        assertEquals(communityId, dto.getCommunityId());
        assertEquals(caseStatusId, dto.getCaseStatusId());
        assertEquals(caseStatus, dto.getCaseStatus());
        assertEquals(createdDate, dto.getCreatedDate());
        assertEquals(lastModifiedDate, dto.getLastModifiedDate());
        assertEquals(createdBy, dto.getCreatedBy());
        assertEquals(lastModifiedBy, dto.getLastModifiedBy());
    }

    @Test
    void testSettersAndGetters() {
        LinkCommunityCaseStatusDTO dto = new LinkCommunityCaseStatusDTO(
                1L, "comm", 2, "Closed", new Date(), new Date(), "user1", "user2"
        );

        dto.setId(10L);
        dto.setCommunityId("comm-10");
        dto.setCaseStatusId(20);
        dto.setCaseStatus("InProgress");
        dto.setCreatedBy("user10");
        dto.setLastModifiedBy("user20");
        Date now = new Date();
        dto.setCreatedDate(now);
        dto.setLastModifiedDate(now);

        assertEquals(10L, dto.getId());
        assertEquals("comm-10", dto.getCommunityId());
        assertEquals(20, dto.getCaseStatusId());
        assertEquals("InProgress", dto.getCaseStatus());
        assertEquals("user10", dto.getCreatedBy());
        assertEquals("user20", dto.getLastModifiedBy());
        assertEquals(now, dto.getCreatedDate());
        assertEquals(now, dto.getLastModifiedDate());
    }
}
