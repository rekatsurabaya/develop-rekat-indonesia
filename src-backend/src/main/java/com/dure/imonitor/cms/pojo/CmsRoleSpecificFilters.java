package com.dure.imonitor.cms.pojo;

import java.util.List;

import lombok.Data;

@Data
public class CmsRoleSpecificFilters {
		private List<Long> fullCheckedContentID;
		private List<Long> halfChckedParentId;

}
