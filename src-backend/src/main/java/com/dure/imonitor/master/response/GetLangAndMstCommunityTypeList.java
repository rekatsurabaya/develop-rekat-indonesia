package com.dure.imonitor.master.response;

import java.util.List;

import com.dure.imonitor.community.model.MasterLanguage;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetLangAndMstCommunityTypeList {

	List<GetMasterCommunityTypeList> getMasterCommunityTypeList;
	
	
	List<MasterLanguage> langList;
}
