package com.dure.imonitor.cases.dto;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class SurveyBasicDetailsResponseDTOTest {

    @Test
    void testAllArgsConstructorAndGetters() {
        SurveyBasicDetailsResponseDTO dto = new SurveyBasicDetailsResponseDTO(
            "India",
            "John Doe",
            "OpenAI",
            "IN"
        );

        assertEquals("India", dto.getCountryfromSurvey());
        assertEquals("John Doe", dto.getName());
        assertEquals("OpenAI", dto.getOrganizationName());
        assertEquals("IN", dto.getIsocode());
    }

    @Test
    void testSetters() {
        SurveyBasicDetailsResponseDTO dto = new SurveyBasicDetailsResponseDTO(
            "India",
            "John Doe",
            "OpenAI",
            "IN"
        );

        dto.setCountryfromSurvey("USA");
        dto.setName("Jane Smith");
        dto.setOrganizationName("Example Org");
        dto.setIsocode("US");

        assertEquals("USA", dto.getCountryfromSurvey());
        assertEquals("Jane Smith", dto.getName());
        assertEquals("Example Org", dto.getOrganizationName());
        assertEquals("US", dto.getIsocode());
    }
}
