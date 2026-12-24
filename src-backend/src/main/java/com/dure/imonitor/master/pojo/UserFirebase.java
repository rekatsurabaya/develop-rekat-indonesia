package com.dure.imonitor.master.pojo;

import java.util.Map;

import com.dure.imonitor.master.response.ChatResponse;
import com.dure.imonitor.master.response.InformationResponse;
import com.dure.imonitor.master.response.NearmeResponse;
import com.dure.imonitor.master.response.RedeemResponse;
import com.dure.imonitor.master.response.ServiceResponse;
import com.dure.imonitor.master.response.ShareResponse;
import com.dure.imonitor.master.response.SurveyResponse;

import lombok.Data;

@Data
public class UserFirebase {

	 private Map<String, InformationResponse> information;
	 private Map<String, NearmeResponse> nearme;
	 private Map<String, ChatResponse> chat;
	 private Map<String, RedeemResponse> redeem;
	 private Map<String, ServiceResponse> service;
	 private Map<String, SurveyResponse> survey;
	 private Map<String, ShareResponse> share;
	

	 
}
