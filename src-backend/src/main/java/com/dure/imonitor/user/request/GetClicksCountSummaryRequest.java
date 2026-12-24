package com.dure.imonitor.user.request;



import java.util.Date;
import java.util.List;

import jakarta.annotation.Nullable;
import lombok.Data;

@Data

public class GetClicksCountSummaryRequest {
	@Nullable
	private Date startDate;
	@Nullable
    private Date endDate;
    
    @Nullable
    private List<String> videoIds;

}
