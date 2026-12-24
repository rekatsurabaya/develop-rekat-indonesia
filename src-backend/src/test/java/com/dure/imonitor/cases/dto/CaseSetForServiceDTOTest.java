package com.dure.imonitor.cases.dto;

import com.dure.imonitor.cases.model.CommunityCaseCategory;
import com.dure.imonitor.cases.model.CommunityCaseSupport;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CaseSetForServiceDTOTest {

    @Test
    void testDefaultConstructorAndSetters() {
        CaseSetForServiceDTO dto = new CaseSetForServiceDTO();
        dto.setId(10L);
        dto.setCommunityId("COMM-X");
        dto.setUserId(99L);
        dto.setServiceId(123L);
        dto.setServiceName("Nutrition Service");

        CommunicationDetails comm = new CommunicationDetails();
        LocationDetails loc = new LocationDetails();
        UserDetails user = new UserDetails();
        CaseStatus status = new CaseStatus();

        dto.setCommunicationDetails(comm);
        dto.setLocationDetails(loc);
        dto.setUserDetails(user);
        dto.setCaseStatus(status);
        dto.setCaseHistory(Collections.singletonList(status));
        dto.setQuestionResponse(Collections.singletonList(new QuestionResponse()));

        assertEquals(10L, dto.getId());
        assertEquals("COMM-X", dto.getCommunityId());
        assertEquals("Nutrition Service", dto.getServiceName());
        assertEquals(123L, dto.getServiceId());
        assertEquals(99L, dto.getUserId());
        assertEquals(comm, dto.getCommunicationDetails());
        assertFalse(dto.getCaseReadByAdmin());
    }

    @Test
    void testFullArgsConstructor() {
        CommunicationDetails comm = new CommunicationDetails();
        UserDetails user = new UserDetails();
        CaseStatus status = new CaseStatus();
        LocationDetails loc = new LocationDetails();
        Date now = new Date();
        List<CaseStatus> history = Collections.singletonList(status);
        List<QuestionResponse> qResponses = Collections.singletonList(new QuestionResponse());
        List<CommunityCaseCategory> categories = Collections.singletonList(new CommunityCaseCategory());
        List<CommunityCaseSupport> reports = Collections.singletonList(new CommunityCaseSupport());
        NearmeCaseIdDetails nearmeCaseId = new NearmeCaseIdDetails();
        NearmeDetails nearmeDetails = new NearmeDetails();

        CaseSetForServiceDTO dto = new CaseSetForServiceDTO(
                1L, "COMM-01", 2L, comm, 3L, "Mental Health", 4L, user,
                status, history, qResponses, loc, true, "2024-05-15", now, now,
                "admin", "editor", "Online", categories, reports, nearmeCaseId,
                nearmeDetails, 11L, "HW-123", "Info", false
        );

        assertEquals("COMM-01", dto.getCommunityId());
        assertEquals("Mental Health", dto.getServiceName());
        assertEquals("admin", dto.getCreatedBy());
        assertEquals("Online", dto.getChannelType());
        assertEquals("HW-123", dto.getHealthWorkerUserName());
        assertFalse(dto.getCommunityService());
    }

    @Test
    void testToStringContainsValues() {
        CaseSetForServiceDTO dto = new CaseSetForServiceDTO();
        dto.setCommunityId("COMM-XYZ");
        dto.setServiceName("Dental");

        String output = dto.toString();
        assertTrue(output.contains("COMM-XYZ"));
        assertTrue(output.contains("Dental"));
    }

    @Test
    void testEqualsAndHashCode() {
        CaseSetForServiceDTO dto1 = new CaseSetForServiceDTO();
        dto1.setId(1L);
        dto1.setCommunityId("COMM");

        CaseSetForServiceDTO dto2 = new CaseSetForServiceDTO();
        dto2.setId(1L);
        dto2.setCommunityId("COMM");

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }
}
