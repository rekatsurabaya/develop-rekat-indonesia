package com.dure.imonitor.twilio.survey.util;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.twilio.twiml.Body;
import com.twilio.twiml.Message;
import com.twilio.twiml.MessagingResponse;
import com.twilio.twiml.TwiMLException;

/**
 * Class responsible of returning the appropriate TwiMLResponse based on the question
 * it receives
 */
public class TwilioSMSQuestionBuilder implements QuestionBuilder {
    QuestionResponse question;
    private String booleanInstructions =
            "For the next question, type 1 for yes, and 0 for no. ";
    private String numericInstrunctions =
            "For the next question, please answer with a number. ";
    private String errorMessage =
            "We are sorry, there are no more questions available for this survey. Thank you.";

    public TwilioSMSQuestionBuilder(QuestionResponse question) {
        this.question = question;
    }

    /**
     * Bases on the question's type, a specific method is called. This method will construct
     * the specific TwiMLResponse
     */
    @Override
    public String build() throws TwiMLException {
      //  switch (question.getType()) {
//            case "numeric":
//                return renderTwiMLMessage(question.getBody());
//            case "yes-no":
//                return renderTwiMLMessage( question.getBody());
//            default:
                return renderTwiMLMessage(question.getQuestion());
     //   }
    }

    @Override
    public String buildNoMoreQuestions() throws TwiMLException {
        return renderTwiMLMessage(errorMessage);
    }

    private String renderTwiMLMessage(String content) throws TwiMLException {
//        return new MessagingResponse.Builder()
//                .message(new Message.Builder().body(new Body(content)).build())
//                .build()
//                .toXml();
        return new MessagingResponse.Builder()
                .message(new Message.Builder().body(new Body(content)).build())
                .build()
                .toXml();
    }
}
