package com.dure.imonitor.cases.dto;

import com.dure.imonitor.cases.model.CommunityCaseCategory;
import com.dure.imonitor.cases.model.CommunityCaseSupport;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.user.pojo.LocationDetails;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticCaseSetServiceQuestionAnswersDTOTest {

    @Test
    void testConstructorWithHealthWorkerId() {
        Date now = new Date();

        AnalyticCaseSetServiceQuestionAnswersDTO dto =
                new AnalyticCaseSetServiceQuestionAnswersDTO(
                        1L, 101L, "COMM001", 501L, 1L,
                        "John", "J", now, 1001L, "ANC Service", "Open",
                        Collections.emptyList(), "Mobile", Collections.emptyList(),
                        new LocationDetails(), Collections.emptyList(), Collections.emptyList(),
                        now, "Township1", 888L
                );

        assertEquals(1L, dto.getId());
        assertEquals("John", dto.getUserName());
        assertEquals("ANC Service", dto.getServiceName());
        assertEquals("Township1", dto.getTownship());
        assertEquals(888L, dto.getHealthWorkerId());
    }

    @Test
    void testConstructorWithCompleteCaseStatus() {
        Date now = new Date();
        CaseStatus completeStatus = new CaseStatus();
        completeStatus.setStatus("Completed");

        AnalyticCaseSetServiceQuestionAnswersDTO dto =
                new AnalyticCaseSetServiceQuestionAnswersDTO(
                        1L, 102L, "COMM002", 502L, 2L,
                        "Alice", "Ally", now, 1002L, "Immunization", "Closed",
                        Collections.emptyList(), "Web", Collections.emptyList(),
                        new LocationDetails(), Collections.emptyList(), Collections.emptyList(),
                        now, "Township2", completeStatus
                );

        assertEquals("Alice", dto.getUserName());
        assertEquals("Completed", dto.getCompleteCasesattus().getStatus());
    }

    @Test
    void testToStringAndEquality() {
        Date now = new Date();
        AnalyticCaseSetServiceQuestionAnswersDTO dto1 = new AnalyticCaseSetServiceQuestionAnswersDTO(
                1L, 103L, "COMM003", 503L, 3L,
                "Bob", "B", now, 1003L, "TB Screening", "Pending",
                Collections.emptyList(), "IVRS", Collections.emptyList(),
                new LocationDetails(), Collections.emptyList(), Collections.emptyList(),
                now, "Township3", 777L
        );

        AnalyticCaseSetServiceQuestionAnswersDTO dto2 = new AnalyticCaseSetServiceQuestionAnswersDTO(
                1L, 103L, "COMM003", 503L, 3L,
                "Bob", "B", now, 1003L, "TB Screening", "Pending",
                Collections.emptyList(), "IVRS", Collections.emptyList(),
                new LocationDetails(), Collections.emptyList(), Collections.emptyList(),
                now, "Township3", 777L
        );

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertTrue(dto1.toString().contains("Bob"));
    }
}
