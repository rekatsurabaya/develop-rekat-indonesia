package com.dure.imonitor.cases.response;

import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import com.dure.imonitor.cases.pojo.QuestionResponse;

import lombok.Data;

@Data
public class CaseSetSurveyDTO {
    private Long id;
    private String communityId;
    private String sectionId;
    private String surveyName;
    private String surveyId;
    private String userId;
    private String status;
    private Date createdDate;
    // Add other needed fields

    // Getters and Setters
}
