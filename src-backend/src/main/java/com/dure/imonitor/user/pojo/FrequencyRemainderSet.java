package com.dure.imonitor.user.pojo;

import java.util.List;

import lombok.Data;

@Data
public class FrequencyRemainderSet {

	private Integer remainderSetNumber;
	
	private String remainderSetForTimeConfiguration;
	
	private String remainderSetForRemainderType;
	
	private String remainderSetForIntervalSelection;
	
	private List<IntervalSection> intervalSectionList;
}
