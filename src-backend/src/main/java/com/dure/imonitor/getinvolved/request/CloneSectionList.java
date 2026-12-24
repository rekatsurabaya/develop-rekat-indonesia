package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class CloneSectionList {

	private Long sectionId;
	private List<Long> questions;
}
