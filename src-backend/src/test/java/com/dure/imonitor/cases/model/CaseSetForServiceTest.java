package com.dure.imonitor.cases.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.*;

import com.dure.imonitor.cases.dto.CaseSetForServiceDTO;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CaseSetForServiceTest {

    private CaseSetForService caseSet;

    @BeforeEach
    void setUp() {
        caseSet = new CaseSetForService();
        caseSet.setId(1L);
        caseSet.setCommunityId("community1");
        caseSet.setUserId(100L);
        caseSet.setServiceId(200L);
        caseSet.setLanguageId(1L);
        caseSet.setServiceName("Test Service");
        caseSet.setCreatedBy("admin");
        caseSet.setCreatedDate(new Date());
        caseSet.setLastModifiedBy("admin2");
        caseSet.setLastModifiedDate(new Date());

        CommunicationDetails communicationDetails = new CommunicationDetails();
        communicationDetails.setChannel("MOBILE");
        caseSet.setCommunicationDetails(communicationDetails);

        caseSet.setCaseStatus(new CaseStatus());
        caseSet.setCaseHistory(List.of(new CaseStatus()));
        caseSet.setQuestionResponse(List.of(new QuestionResponse()));
        caseSet.setLocationDetails(new LocationDetails());
        caseSet.setUserDetails(new UserDetails());
        caseSet.setCaseReadByAdmin(true);
        caseSet.setOfflineDate(new Date());
        caseSet.setCaseCategory(new ArrayList<>());
        caseSet.setCaseReport(new ArrayList<>());

        caseSet.setNearmeCaseIdDetails(new NearmeCaseIdDetails());
        caseSet.setNearmeDetails(new NearmeDetails());
        caseSet.setHealthWorkerId(300L);
        caseSet.setHealthWorkerUsername("healthworker");
        caseSet.setServiceInfo("Info");
        caseSet.setCommunityService(true);
    }

    @Test
    void testGetCaseSetForServiceDTO() {
        CaseSetForServiceDTO dto = caseSet.getCaseSetForServiceDTO();

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getCommunityId()).isEqualTo("community1");
        assertThat(dto.getUserId()).isEqualTo(100L);
        assertThat(dto.getServiceId()).isEqualTo(200L);
        assertThat(dto.getCommunicationDetails().getChannel()).isEqualTo("MOBILE");
    }

    @Test
    void testEqualsAndHashCode() {
        CaseSetForService another = new CaseSetForService();
        another.setId(1L);
        another.setCommunityId("community1");
        another.setUserId(100L);

        assertThat(caseSet).isEqualTo(caseSet);
        assertThat(caseSet.hashCode()).isEqualTo(caseSet.hashCode());
    }

    @Test
    void testParameterizedConstructor1() {
        CaseSetForService service = new CaseSetForService(
            2L, "communityX", 101L, new CommunicationDetails(),
            201L, "serviceName", 2L, new UserDetails(),
            new CaseStatus(), List.of(new QuestionResponse()), new Date()
        );

        assertThat(service.getId()).isEqualTo(2L);
        assertThat(service.getCommunityId()).isEqualTo("communityX");
    }

    @Test
    void testParameterizedConstructor2() {
        CaseSetForService service = new CaseSetForService(
            3L, "communityY", 102L, new CommunicationDetails(), 202L,
            "TestService", 3L, new UserDetails(), new CaseStatus(),
            List.of(new CaseStatus()), List.of(new QuestionResponse()), List.of(new CommunityCaseSupport()),
            true, "userA", new Date()
        );

        assertThat(service.getServiceId()).isEqualTo(202L);
        assertThat(service.getCaseReadByAdmin()).isTrue();
    }

    @Test
    void testParameterizedConstructor3() {
        CaseSetForService service = new CaseSetForService(
            4L, "communityZ", 103L, new CommunicationDetails(), 203L,
            "TestServiceZ", 4L, new UserDetails(), new CaseStatus(),
            List.of(new CaseStatus()), List.of(new QuestionResponse()), List.of(new CommunityCaseSupport()),
            false, "userB", new Date(), new NearmeCaseIdDetails(), new NearmeDetails(),
            400L, "healthworkerZ", "feedbackTypeZ"
        );

        assertThat(service.getFeedbackType()).isEqualTo("feedbackTypeZ");
    }
}
