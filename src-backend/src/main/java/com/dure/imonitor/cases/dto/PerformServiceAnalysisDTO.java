package com.dure.imonitor.cases.dto;

import com.dure.imonitor.cases.response.GetServiceAnalysisByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetServiceByCommunityIdResponse;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
public class PerformServiceAnalysisDTO {
    private Map<Long, GetApplicantByFilterResponse> userApplication;
    private List<GetServiceAnalysisByCommunityIdResponse> serviceAnalysisByCommunityIdResponseList;
    private String communityId;
    private Long languageId;
    private String selectedOption;
    private Integer fixedHeaderCount;
    private List<GetServiceByCommunityIdResponse> serviceLists;
    private List<GetRegistrationQuestionsResponse> registrationQuestions;
    private Map<String, String> translations;
    private SXSSFWorkbook workbook;
    private Sheet sheet;
    private SXSSFSheet sxssfSheet;
    private CellStyle cellStyle;
    private Map<String, String> locationMasterMap;
    private HashMap<String, Long> column;
    private LinkedList<String> columnName;
    private Map<Long, DeviceDetails> deviceDetailsByUserId;
    private Integer deviceDetailsStartColumn;
}
