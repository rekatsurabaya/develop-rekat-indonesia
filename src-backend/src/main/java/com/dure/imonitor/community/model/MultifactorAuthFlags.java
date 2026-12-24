package com.dure.imonitor.community.model;

import lombok.Data;

@Data
public class MultifactorAuthFlags {
	private Boolean facebookFlag = Boolean.FALSE;
	private Boolean googleFlag = Boolean.FALSE;
	private Boolean emailFlag = Boolean.FALSE;
}
