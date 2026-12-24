package com.dure.imonitor.opendashboard.pojo;
import lombok.Data;

@Data
public class ServiceWiseCount {
	private Long serviceId;
	private Long count;
	private String serviceName;

}
