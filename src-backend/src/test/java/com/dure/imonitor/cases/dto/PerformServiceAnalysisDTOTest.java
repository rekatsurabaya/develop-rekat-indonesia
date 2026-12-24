package com.dure.imonitor.cases.dto;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.junit.jupiter.api.Test;

import com.dure.imonitor.cases.response.GetServiceAnalysisByCommunityIdResponse;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;

public class PerformServiceAnalysisDTOTest {

    @Test
    void testBuilderAndGettersSetters() {
        Map<Long, GetApplicantByFilterResponse> userApplication = new HashMap<>();
        List<GetServiceAnalysisByCommunityIdResponse> serviceAnalysisList = new ArrayList<>();
        String communityId = "community123";
        Map<String, String> translations = new HashMap<>();
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");
        SXSSFSheet sxssfSheet = workbook.getSheetAt(0);
        CellStyle cellStyle = workbook.createCellStyle();
        Map<String, String> locationMasterMap = new HashMap<>();
        HashMap<String, Long> column = new HashMap<>();
        LinkedList<String> columnName = new LinkedList<>();

        PerformServiceAnalysisDTO dto = PerformServiceAnalysisDTO.builder()
                .userApplication(userApplication)
                .serviceAnalysisByCommunityIdResponseList(serviceAnalysisList)
                .communityId(communityId)
                .translations(translations)
                .workbook(workbook)
                .sheet(sheet)
                .sxssfSheet(sxssfSheet)
                .cellStyle(cellStyle)
                .locationMasterMap(locationMasterMap)
                .column(column)
                .columnName(columnName)
                .build();

        assertEquals(userApplication, dto.getUserApplication());
        assertEquals(serviceAnalysisList, dto.getServiceAnalysisByCommunityIdResponseList());
        assertEquals(communityId, dto.getCommunityId());
        assertEquals(translations, dto.getTranslations());
        assertEquals(workbook, dto.getWorkbook());
        assertEquals(sheet, dto.getSheet());
        assertEquals(sxssfSheet, dto.getSxssfSheet());
        assertEquals(cellStyle, dto.getCellStyle());
        assertEquals(locationMasterMap, dto.getLocationMasterMap());
        assertEquals(column, dto.getColumn());
        assertEquals(columnName, dto.getColumnName());

        // Test setters (just change some values and assert)
        dto.setCommunityId("newCommunity");
        assertEquals("newCommunity", dto.getCommunityId());

        Map<String, String> newTranslations = new HashMap<>();
        newTranslations.put("key", "value");
        dto.setTranslations(newTranslations);
        assertEquals(newTranslations, dto.getTranslations());
    }
}

