package com.dure.imonitor.project.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectWarning {

	private String type;
	private String message;
	private Long count;
}
