package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "master_paymentGatewayType")
public class MasterPaymentGatewayType extends BaseDocument {

	public static final String SEQUENCE_NAME = "masterPaymentGatewayType_sequence";
	@Id
	private Long id;

	private String paymentGatewayType;

	private String paymentGatewayName;

	private String paymentGatewayShortName;

	private Boolean isActive = Boolean.TRUE;

	public MasterPaymentGatewayType(Long id, String paymentGatewayType, String paymentGatewayName,
			String paymentGatewayShortName, Boolean isactive) {
		super();
		this.id = id;
		this.paymentGatewayType = paymentGatewayType;
		this.paymentGatewayName = paymentGatewayName;
		this.paymentGatewayShortName = paymentGatewayShortName;
		this.isActive = isActive;
	}

}
