package com.dure.imonitor.twilio.survey.models;

import java.util.Date;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;
@Data
@Entity
@Document(collection = "Twilio_Select_Option")
public class TwilioSelectOption {
	@Transient
	public static final String SEQUENCE_NAME = "TwilioSelectOption_sequence";
 
  
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;
   
    private String fromNumber;
   
    private Date createdDate;
    
    private String optionSelected;

    private String serviceType;
    public Boolean isActive = Boolean.TRUE;
	public TwilioSelectOption(long id, String fromNumber, Date createdDate, String optionSelected, String serviceType,
			Boolean isActive) {
		super();
		this.id = id;
		this.fromNumber = fromNumber;
		this.createdDate = createdDate;
		this.optionSelected = optionSelected;
		this.serviceType = serviceType;
		this.isActive = isActive;
	}


 
}
