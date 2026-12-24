package com.dure.imonitor.twilio.survey.models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Transient;
import lombok.Data;
@Data
@Entity
@Document(collection = "customer_surveys")
public class Survey {
	@Transient
	public static final String SEQUENCE_NAME = "Survey_sequence";
 
    @OrderBy("id ASC")
    List<Question> questions= new ArrayList<Question>();
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;
   
    private String title;
   
    private Date date;
    
    private String fromNumber;
    private String communityId;
    private String serviceId;
    private String sessionId;
    private String serviceType;
    private String ussdServiceCode;
    private String surveyFrom;
    private String startTime;
    private String endTime;
    private int questionIndex;
    
 


    public Survey() {
    }

    public Survey(String title, Date date, String fromNumber, String serviceType,String ussdServiceCode) {
        this.title = title;
        this.date = date;
        this.fromNumber = fromNumber;
        this.serviceType=serviceType;
        this.ussdServiceCode=ussdServiceCode;
    }

   

    public Question getQuestionByNumber(int number) {
        return isValidQuestionNumber(number) ? questions.get(number - 1) : null;
    }

    public boolean isValidQuestionNumber(int number) {
        return number > 0 && number <= questions.size();
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }

    public boolean isLastQuestion(Question currentQuestion) {
        int nextNumber = getNextQuestionNumber(currentQuestion);
        return !isValidQuestionNumber(nextNumber);
    }

    public int getNextQuestionNumber(Question currentQuestion) {
        return questions.indexOf(currentQuestion) + 2;
    }
}
