package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.SectionDetails;

import lombok.Data;

@Data
public class EditSectionRequest {

    private String communityId;
    private Long surveyId;
    private Long sectionId;
    private List<SectionDetails> sectionDetailsList;
}
