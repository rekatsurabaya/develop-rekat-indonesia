package com.dure.imonitor.twilio.survey.models;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
@Data
@Entity
public class Response {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

  
    private String response;

  
    private String sessionSid;

  
    private Long questionId;

  
    private Date date;

    /**
     * The next three field are necessary for Mustache templating engine
     */
   
    private boolean isText;

   
    private boolean isNumeric;

  
    private boolean isYesNo;

    public Response() {
    }

    public Response(String response, String sessionSid, Long questionId, Date date) {
        this.response = response;
        this.sessionSid = sessionSid;
        this.questionId = questionId;
        this.date = date;
        this.isText = false;
        this.isNumeric = false;
        this.isYesNo = false;
//        if (question.getType().compareTo("text") == 0) {
//            this.isText = true;
//        } else if (question.getType().compareTo("numeric") == 0) {
//            this.isNumeric = true;
//        } else if (question.getType().compareTo("yes-no") == 0) {
//            this.isYesNo = true;
//        }
    }

   

    public boolean isRecording() {
        return this.getResponse().contains("/Recordings/") && this.getResponse().startsWith("https");
    }
}
