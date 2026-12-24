package com.dure.imonitor.user.pojo;

import java.util.List;

import lombok.Data;

@Data
public class ComponentList {
	
	private List<ComponentVariables> dashboardSections;
	private List<ComponentVariables> mobileSections;
	
}
