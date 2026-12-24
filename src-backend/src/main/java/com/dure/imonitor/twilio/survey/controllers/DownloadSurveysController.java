package com.dure.imonitor.twilio.survey.controllers;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.util.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.service.CaseSetSurveyService;
import com.dure.imonitor.getinvolved.service.SurveyService;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.twilio.survey.util.SurveyExcelGenerator;

@RestController
public class DownloadSurveysController {
    @Autowired
    CaseSetSurveyService surveyService;
    @Autowired
	private SurveyService service;
    @Autowired
   	private CaseSetSurveyService caseSetSurveyService;
    @SuppressWarnings("rawtypes")
	@PostMapping(value = "/download/customerSurvey.xlsx")
    public ResponseEntity excelCustomersReport(@RequestBody TwilioRequestResponse requestResponse) throws IOException {
        List<CaseSetSurvey> surveys = (List<CaseSetSurvey>) surveyService.getCaseSetSurveyBySurveyTypeAndCommunityDetails(requestResponse);	
		ByteArrayInputStream in = SurveyExcelGenerator.customersToExcel(surveys,service,requestResponse,caseSetSurveyService);
	    return
                ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=customerSurveys.xlsx")
                    .body(IOUtils.toByteArray(in));
    }
}
