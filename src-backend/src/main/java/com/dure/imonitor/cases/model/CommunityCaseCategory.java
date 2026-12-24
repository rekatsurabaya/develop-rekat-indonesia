package com.dure.imonitor.cases.model;

import java.io.Serializable;

import lombok.Data;

@Data
public class CommunityCaseCategory implements Serializable {

	private Long categoryId;
	private String categoryName;
	private String categoryDescription;
}
