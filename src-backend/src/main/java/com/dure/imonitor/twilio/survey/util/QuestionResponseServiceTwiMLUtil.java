package com.dure.imonitor.twilio.survey.util;


import com.dure.imonitor.cases.model.CaseSetForService;
import com.twilio.twiml.Body;
import com.twilio.twiml.Gather;
import com.twilio.twiml.Hangup;
import com.twilio.twiml.Message;
import com.twilio.twiml.MessagingResponse;
import com.twilio.twiml.Method;
import com.twilio.twiml.Play;
import com.twilio.twiml.Record;
import com.twilio.twiml.Redirect;
import com.twilio.twiml.Say;
import com.twilio.twiml.TwiML;
import com.twilio.twiml.TwiMLException;
import com.twilio.twiml.VoiceResponse;

public class QuestionResponseServiceTwiMLUtil {

    public static String redirect(int nextQuestionNumber, CaseSetForService survey, String contextPath) throws TwiMLException {
        String nextQuestionURL = contextPath+"/survey/question?service=" + survey.getId() + "&question=" + survey.getQuestionIndex();
        return redirect(nextQuestionURL, Method.POST).toXml();
    }

    public static String redirectPost(String url) throws TwiMLException {
        return redirect(url, Method.POST).toXml();
    }

    private static TwiML redirect(String url, Method method) {
        return new VoiceResponse.Builder()
                .redirect(new Redirect.Builder().url(url).method(method).build())
                .build();
    }

    public static Record record(CaseSetForService question, String contextPath) {
        return new Record.Builder()
                .action(contextPath+"/saveResponseService?serviceId="+question.getId()+"&qid=" + question.getQuestionIndex())
                .method(Method.POST)
                .transcribe(true)
                .transcribeCallback(contextPath+"/saveResponseService?serviceId="+question.getId()+"&qid=" + question.getQuestionIndex())
                .maxLength(60)
                .build();
    }

    public static Gather gather(CaseSetForService question, String contextPath) {
        return new Gather.Builder()
                .action(contextPath+"/saveResponseService?serviceId="+question.getId()+"&qid=" + question.getQuestionIndex())
                .method(Method.POST)
                .finishOnKey("#")
                .build();
    }

    public static String voiceResponse(String message, String surveyFrom) throws TwiMLException {
    	if(message!=null && message.contains("https:")) {
    		  return new VoiceResponse.Builder()
    	        		.play(new Play.Builder(message).build())
    	                .hangup(new Hangup())
    	                .build()
    	                .toXml();
    		
    	}
        return new VoiceResponse.Builder()
        	    .say(new Say.Builder(message).build())
                .hangup(new Hangup())
                .build()
                .toXml();
    }

    public static String messagingResponse(String message) throws TwiMLException {
        return new MessagingResponse.Builder()
                .message(new Message.Builder().body(new Body(message)).build())
                .build()
                .toXml();
    }

	public static String voiceResponseWithRedirect(
			String message, String questionUrl, String surveyFrom) throws TwiMLException {
    	if(message!=null && message.contains("https:")) {
    		 return new VoiceResponse.Builder()
    				 .play(new Play.Builder(message).build())
    	        		.redirect(new Redirect.Builder().url(questionUrl).method(Method.POST).build())
    	                .build()
    	                .toXml();
  		
  	} return new VoiceResponse.Builder()
                .say(new Say.Builder(message).build())
        		.redirect(new Redirect.Builder().url(questionUrl).method(Method.POST).build())
                .build()
                .toXml();
    }
	
	public static String voiceResponseWithRedirect(
		String questionUrl, String surveyFrom) throws TwiMLException {
    	return new VoiceResponse.Builder()
              //  .say(new Say.Builder(message).build())
        		.redirect(new Redirect.Builder().url(questionUrl).method(Method.POST).build())
                .build()
                .toXml();
    }

    public static String messagingResponseWithRedirect( String redirectUrl) throws TwiMLException {
        return new MessagingResponse.Builder()
               // .message(new Message.Builder().body(new Body(message)).build())
                .redirect(new Redirect.Builder().url(redirectUrl).method(Method.POST).build())
                .build()
                .toXml();
    }
  
}
