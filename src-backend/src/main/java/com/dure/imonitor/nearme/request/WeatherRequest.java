package com.dure.imonitor.nearme.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WeatherRequest {
	
	@NotBlank
    private String city;

}
