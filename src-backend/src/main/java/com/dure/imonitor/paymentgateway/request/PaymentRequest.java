package com.dure.imonitor.paymentgateway.request;

import lombok.Data;

@Data
public class PaymentRequest {

	private String phoneNumber;
	
	private String remark;
	
	private String amount;
	
	private String userName;
	
}
