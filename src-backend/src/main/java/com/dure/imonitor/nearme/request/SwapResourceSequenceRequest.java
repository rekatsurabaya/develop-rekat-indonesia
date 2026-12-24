package com.dure.imonitor.nearme.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SwapResourceSequenceRequest {
	  @NotNull
	    private Long sourceResourceId;

	    @NotNull
	    private Long targetResourceId;
}
