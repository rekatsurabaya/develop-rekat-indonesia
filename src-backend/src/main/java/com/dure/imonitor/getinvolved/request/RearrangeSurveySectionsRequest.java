package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.SectionSequence;

import lombok.Data;

@Data
public class RearrangeSurveySectionsRequest {

	private String communityId;
	private Long surveyId;
	private List<SectionSequence> sectionSequenceList;

}
