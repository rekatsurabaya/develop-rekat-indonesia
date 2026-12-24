package com.dure.imonitor.cases.dto;

import static org.junit.jupiter.api.Assertions.*;

import com.dure.imonitor.cases.dto.ExcelDataFieldsDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.cases.pojo.ServiceQuestionOptionResponseData;
import org.apache.poi.ss.usermodel.Row;
import org.junit.jupiter.api.Test;

import java.util.*;

public class ExcelDataFieldsDTOTest {

    @Test
    void testNoArgsConstructorAndSetters() {
        ExcelDataFieldsDTO dto = new ExcelDataFieldsDTO();

        // Test setters
        dto.setCommunityId("community1");
        dto.setUser(new User());
        dto.setLocationDetails(new LocationDetails());
        dto.setRegistrationInfoList(Collections.emptyList());
        dto.setRow(null);
        dto.setMasterCommunityRole(new MasterCommunityRole());
        dto.setRegQuesData(Collections.emptyMap());
        dto.setMasterServiceList(Collections.emptyList());
        dto.setServiceQuesData(Collections.emptyMap());
        dto.setServiceQuestionOptionResponseDataList(Collections.emptyList());

        // Test getters
        assertEquals("community1", dto.getCommunityId());
        assertNotNull(dto.getUser());
        assertNotNull(dto.getLocationDetails());
        assertNotNull(dto.getRegistrationInfoList());
        assertNull(dto.getRow());
        assertNotNull(dto.getMasterCommunityRole());
        assertNotNull(dto.getRegQuesData());
        assertNotNull(dto.getMasterServiceList());
        assertNotNull(dto.getServiceQuesData());
        assertNotNull(dto.getServiceQuestionOptionResponseDataList());
    }

    @Test
    void testAllArgsConstructor() {
        String communityId = "community2";
        User user = new User();
        LocationDetails locationDetails = new LocationDetails();
        List<RegistrationInfo> regInfoList = new ArrayList<>();
        Row row = null; // assuming Row can be null for test
        MasterCommunityRole masterCommunityRole = new MasterCommunityRole();
        Map<String, RegistrationQuestions> regQuesData = new HashMap<>();
        List<MasterService> masterServiceList = new ArrayList<>();
        Map<String, ServiceQuestions> serviceQuesData = new HashMap<>();
        List<ServiceQuestionOptionResponseData> optionResponseDataList = new ArrayList<>();

        ExcelDataFieldsDTO dto = new ExcelDataFieldsDTO(
                communityId,
                user,
                locationDetails,
                regInfoList,
                row,
                masterCommunityRole,
                regQuesData,
                masterServiceList,
                serviceQuesData,
                optionResponseDataList
        );

        assertEquals(communityId, dto.getCommunityId());
        assertEquals(user, dto.getUser());
        assertEquals(locationDetails, dto.getLocationDetails());
        assertEquals(regInfoList, dto.getRegistrationInfoList());
        assertEquals(row, dto.getRow());
        assertEquals(masterCommunityRole, dto.getMasterCommunityRole());
        assertEquals(regQuesData, dto.getRegQuesData());
        assertEquals(masterServiceList, dto.getMasterServiceList());
        assertEquals(serviceQuesData, dto.getServiceQuesData());
        assertEquals(optionResponseDataList, dto.getServiceQuestionOptionResponseDataList());
    }

    @Test
    void testBuilder() {
        ExcelDataFieldsDTO dto = ExcelDataFieldsDTO.builder()
                .communityId("community3")
                .user(new User())
                .locationDetails(new LocationDetails())
                .registrationInfoList(Collections.emptyList())
                .row(null)
                .masterCommunityRole(new MasterCommunityRole())
                .regQuesData(Collections.emptyMap())
                .masterServiceList(Collections.emptyList())
                .serviceQuesData(Collections.emptyMap())
                .serviceQuestionOptionResponseDataList(Collections.emptyList())
                .build();

        assertEquals("community3", dto.getCommunityId());
    }
}
