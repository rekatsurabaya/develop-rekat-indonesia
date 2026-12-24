package com.dure.imonitor.twilio.survey.util;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.dure.imonitor.twilio.survey.models.Question;
import com.dure.imonitor.twilio.survey.models.Survey;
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
@Service
public class TwiMLUtil {
	@Value("${server.servlet.contextPath}")
	static String contextPath;
    public static String redirect(int nextQuestionNumber, Survey survey) throws TwiMLException {
        String nextQuestionURL = contextPath+"/question?survey=" + survey.getId() + "&question=" + survey.getQuestionIndex();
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

    public static Record record(Survey question) {
    	if("MALAWI".equalsIgnoreCase(question.getSurveyFrom())) {
    		   return new Record.Builder()
    	                .action(contextPath+"/save_response?surveyId="+question.getId()+"&qid=" + question.getQuestionIndex())
    	                .method(Method.POST)
    	                .transcribe(true)
    	                .transcribeCallback(contextPath+"/save_response?surveyId="+question.getId()+"&qid=" + question.getQuestionIndex())
    	                .maxLength(60)
    	                .build();
    	}
        return new Record.Builder()
                .action(contextPath+"/save_response?surveyId="+question.getId()+"&qid=" + question.getQuestionIndex())
                .method(Method.POST)
                .transcribe(true)
                .transcribeCallback(contextPath+"/save_response?surveyId="+question.getId()+"&qid=" + question.getQuestionIndex())
                .maxLength(60)
                .build();
    }

    public static Gather gather(Survey question) {
    	if("MALAWI".equalsIgnoreCase(question.getSurveyFrom())) {
    		 return new Gather.Builder()
    	                .action(contextPath+"/save_response?surveyId="+question.getId()+"&qid=" + question.getQuestionIndex())
    	                .method(Method.POST)
    	                .finishOnKey("#")
    	                .build();
 	}
        return new Gather.Builder()
                .action(contextPath+"/save_response?surveyId="+question.getId()+"&qid=" + question.getQuestionIndex())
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

    public static String messagingResponseWithRedirect(String message, String redirectUrl) throws TwiMLException {
        return new MessagingResponse.Builder()
               // .message(new Message.Builder().body(new Body(message)).build())
                .redirect(new Redirect.Builder().url(redirectUrl).method(Method.POST).build())
                .build()
                .toXml();
    }
    public static List<Question> addQuestionSet(Long surveyId) {
		List<Question> questions = new ArrayList<Question>();
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_03_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"Please tell us the four numbers on the mosquito net label in the upper right corner followed by a # key."));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_04_chi.wav.mp3",
				"numeric",surveyId, new Date(), "Please enter how many years old you are followed by # key."));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_05_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"To select your gender press 1 for male or press 2 for female. "));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_06_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"Please enter how long have you been using this SIM card? Press 1) less than one month 2) one month 3) two months 4) three months 5) four months 6) five or more months. "));

		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_07_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"Are you using all the mosquito nets given to you at the clinic ? Press  1) Yes 2) No. "));

		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_08_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"Please enter how many mosquito nets do you have in your house?  followed by # key. "));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_09_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"Please enter how many people slept in your house last night? followed by # key. "));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_10_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"Please enter How many people slept under a net in your house last night? followed by # key. "));

		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_11_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"If you are not using all of the nets, please tell us your reason why?  Press 1) lost it 2) too hot 3) no place to hang it 4) no mosquitoes now 5) nets do not work 6)Too torn 7) other"));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_12_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"Has anyone in your family taken medicine for Malaria in last 1 month? Press 1 for Yes and 2 for No."));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_13_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				" If Yes, How many?  Enter number followed by # key. "));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_14_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"Of the people taking medicines, how many were diagnosed with malaria in the clinic?  Enter number followed by # key."));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_15_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"Has COVID-19 impacted you and your household? Press 1 for Yes and press 2 for No."));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_16_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"If yes, then how? Press 1) illness 2) death 3) economic hardship 4) lack of access to malaria services 5) all of the above."));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_17_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"If yes, then how? Press 1) illness 2) death 3) economic hardship 4) lack of access to malaria services 5) all of the above."));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_18_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"Would you be willing to answer another survey in a month? Press 1 for yes and 2 for No. "));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_19_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"If yes, why?  Press 1) help community fight malaria 2) chance to win reward."));
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_20_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"""
				Please select the region where you live? Press
				 1) Central
				 2) Northern
				 3) Southern\
				"""));
		if(surveyId==null )
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_21_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"""
				Please select the district where you live? Press
				1) Dedza
				2) Dowa 
				3) Kasungu
				4) Lilongwe
				5) Mchinji
				6) Nkhotakota
				7) Ntcheu
				8) Ntchisi
				9) Salima \
				"""));if(surveyId==null )
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_22_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"""
				Please select the district where you live? Press
				1) Chitipa
				2) Karonga
				3) Likoma
				4) Mzimba
				5) Nkhata Bay
				6) Rumphi\
				"""));if(surveyId==null )
		questions.add(new Question("https://fpss.duredemos.com:443//uploadedfiles/MP3_temp/r2_23_chi.wav.mp3",
				"numeric",surveyId, new Date(),
				"""
				Please select the district where you live? Press
				1) Balaka
				2) Blantyre
				3) Chikwawa
				4) Chiradzulu
				5) Machinga
				6) Mangochi
				7) Mulanje
				8) Mwanza
				9) Nsanje
				10) Thyolo
				11) Phalombe
				12) Zomba
				13) Neno\
				"""));
		return questions;
	}
    
    
    public static List<Question> addQuestionSetMalawi(Long surveyId) {
		List<Question> questions = new ArrayList<Question>();
		questions.add(new Question("Chonde lembani ma nambala anai omwe ali pamwamba, kumanja kwa ka pepala komwe kali pa neti yanu.",
				"numeric",surveyId, new Date(),
				"Please tell us the four numbers on the mosquito net label in the upper right corner followed by a # key."));
		questions.add(new Question("Chonde lembani zaka zanu.",
				"numeric",surveyId, new Date(), "Please enter how many years old you are followed by # key."));
		questions.add(new Question("Ngati ndinu wa mamuna sindikizani 1, ndipo ngati muli wa mkazi sindikizani 2",
				"numeric",surveyId, new Date(),
				"To select your gender press 1 for male or press 2 for female. "));
		questions.add(new Question("""
				Chonde lembani mulingo wa nthawi yomwe  mwakhala mukugwiritsa ntchito sim card imeneyi.
				Sindikizani 1 ngati ndi nthawi yochepera mwezi umodzi
				Sindikizani 2 ngati ndi nthawi yokwana mwezi umodzi
				Sindikizani 3 ngati ndi nthawi yokwana miyezi iwiri
				Sindikizani 4 ngati ndi nthawi yokwana miyezi itatu
				Sindikizani 5 ngati ndi nthawi yokwana miyezi inayi
				Sindikizani 6 ngati ndi nthawi yokwana miyezi  isanu komanso kupitilira\
				""",
				"numeric",surveyId, new Date(),
				"Please enter how long have you been using this SIM card? Press 1) less than one month 2) one month 3) two months 4) three months 5) four months 6) five or more months. "));

		questions.add(new Question("Kodi mwakhala mukugwiritsa ntchito neti yomwe munapatsidwa ku chipatala? Sindikizani 1 ngati mukuvomera, ndipo sindikizani 2 ngati mukukana",
				"numeric",surveyId, new Date(),
				"Are you using all the mosquito nets given to you at the clinic ? Press  1) Yes 2) No. "));

		questions.add(new Question("""
				Chonde lembani chiwerengero cha ma net omwe muli nawo mnyumba mwanu. 
				Mukatero,\
				""",
				"numeric",surveyId, new Date(),
				"Please enter how many mosquito nets do you have in your house?  followed by # key. "));
		questions.add(new Question(" Chonde lembani chiwerengero cha anthu omwe anagona mnyumba mwanu usiku wapitawu .",
				"numeric",surveyId, new Date(),
				"Please enter how many people slept in your house last night? followed by # key. "));
		questions.add(new Question("""
				 Chonde lembani chiwerengero cha anthu omwe anagona mu net mu usikuwu.
				Mukatero, sindikizani chizindikiro chofanana ndi makwerero.\
				""",
				"numeric",surveyId, new Date(),
				"Please enter How many people slept under a net in your house last night? followed by # key. "));

//		questions.add(new Question("Ngati simukugwiritsa ntchito neti yanu chonde tiuzeni chifukwa chomwe simukuigwiritsira ntchito.\r\n"
//				+ "Sindikizani\r\n"
//				+ "1 ngati inatayika\r\n"
//				+ "2 ngati mumamva kutentha kwambiri\r\n"
//				+ "3 ngati mukusowa poipachika\r\n"
//				+ "4 ngati kulibe udzuzu\r\n"
//				+ "5 ngati mukuti neti siigwira ntchito polimbana ndi malungo\r\n"
//				+ "6 ngati inang’ambika\r\n"
//				+ "7 ngati pali zifukwa zina",
//				"numeric",surveyId, new Date(),
//				"If you are not using all of the nets, please tell us your reason why?  Press 1) lost it 2) too hot 3) no place to hang it 4) no mosquitoes now 5) nets do not work 6)Too torn 7) other"));
//		questions.add(new Question("Kodi m’banja mwanu alipo yemwe wamwa mankhwala amalungo mmwezi umodzi wapitawu?\r\n"
//				+ "Sindikizani 1 ngati mukuvomera, ndipo sindikizani 2 ngati mukukana",
//				"numeric",surveyId, new Date(),
//				"Has anyone in your family taken medicine for Malaria in last 1 month? Press 1 for Yes and 2 for No."));
//		questions.add(new Question(" Ngati munavomereza, ndi anthu angati omwe amwa mankhwala amalungowa.\r\n"
//				+ "Mukatero, sindikizani chizindikiro chofanana ndi makwerero. ",
//				"numeric",surveyId, new Date(),
//				" If Yes, How many?  Enter number followed by # key. "));
//		questions.add(new Question(" Mwa omwe akumwa mankhwalawa ndiangati omwe anawapeza ndi malungo kuchipatala? Lembani nambala \r\n"
//				+ "Mukatero, sindikizani chizindikiro chofanana ndi makwerero.",
//				"numeric",surveyId, new Date(),
//				"Of the people taking medicines, how many were diagnosed with malaria in the clinic?  Enter number followed by # key."));
//		questions.add(new Question("Kodi mliri wa Covid-19 wakukhudzani inu ndi banja lanu?  Sindikizani 1 ngati mukuvomera ndipo sindikizani 2 ngati mukukana",
//				"numeric",surveyId, new Date(),
//				"Has COVID-19 impacted you and your household? Press 1 for Yes and press 2 for No."));
//		questions.add(new Question("Ngati mwavomereza , mwakhudzidwa  motani? \r\n"
//				+ "Sindikizani 1 ngati ndimbali ya matenda\r\n"
//				+ "Sindikizani 2 ngati mwakhudzidwa ndi imfa \r\n"
//				+ "Sindikizani 3 ngati mwakhudzidwa ku mbali ya zachuma\r\n"
//				+ "Sindikikizani 4 ngati mumalephera kupeza thandizo lokhudzana ndimatenda a malungo\r\n"
//				+ "Sindikizani 5 ngati ndizonse zatchulidwazi",
//				"numeric",surveyId, new Date(),
//				"If yes, then how? Press 1) illness 2) death 3) economic hardship 4) lack of access to malaria services 5) all of the above."));
//		questions.add(new Question("Kodi kuti muthane ndi malungo ndi thandizo lanji lomwe mukusowa?\r\n"
//				+ "Sindikizani 1 ngati pakufunika ma neti ena \r\n"
//				+ "Sindikizani 2 ngati mukufuna mauthenga okhudza matenda a malungo\r\n"
//				+ "Sindikikizani 3 ngati mukufuna zidziwitso zokhudza matenda a malungo mdera lanu \r\n"
//				+ "Sindikizani 4 ngati mukufuna mankhwala\r\n"
//				+ "Sindikizani 5 ngati ndizonse zatchulidwazi",
//				"numeric",surveyId, new Date(),
//				"If yes, then how? Press 1) illness 2) death 3) economic hardship 4) lack of access to malaria services 5) all of the above."));
//		questions.add(new Question("Kodi muli odzipereka kuchita nawo kafukufuku wina? Sindikizani 1 ngati mukuvomera, sindikizani 2 ngati mukukana\r\n"
//				+ "",
//				"numeric",surveyId, new Date(),
//				"Would you be willing to answer another survey in a month? Press 1 for yes and 2 for No. "));
//		questions.add(new Question("Nchifukwa chiyani  mwavomera?\r\n"
//				+ "Sindikizani 1 ngati mukufuna kuthandiza dera lanu polimbana ndi matenda a malungo\r\n"
//				+ "Sindikizani 2 ngati cholinga chanu ndikupata mphoto.",
//				"numeric",surveyId, new Date(),
//				"If yes, why?  Press 1) help community fight malaria 2) chance to win reward."));
//		questions.add(new Question("Chonde sankhani chigawo chomwe mukukhala.\r\n"
//				+ " Sindikizani 1 ngati ndi chigawo chapakati\r\n"
//				+ " Sindikizani 2 ngati ndi chigawo chakumpoto\r\n"
//				+ " Sindikizani 3 ngati ndi chigawo chakummwera",
//				"numeric",surveyId, new Date(),
//				"Please select the region where you live? Press\r\n"
//				+ " 1) Central\r\n"
//				+ " 2) Northern\r\n"
//				+ " 3) Southern"));
//		if(surveyId==null )
//		questions.add(new Question("Chonde sankhani boma lomwe mukukhala. \r\n"
//				+ "Sindikizani 1 ngati ndi Dedza\r\n"
//				+ "Sindikizani 2 ngati ndi Dowa\r\n"
//				+ "Sindikizani 3 ngati ndi Kasungu\r\n"
//				+ "Sindikizani 4 ngati ndi Lilongwe\r\n"
//				+ "Sindikizani 5 ngati ndi Mchinji\r\n"
//				+ "Sindikizani 6 ngati ndi Nkhotakota\r\n"
//				+ "Sindikizani 7 ngati ndi Ntcheu\r\n"
//				+ "Sindikizani 8 ngati ndi Ntchisi\r\n"
//				+ "Sindikizani 9 ngati ndi Salima     ",
//				"numeric",surveyId, new Date(),
//				"Please select the district where you live? Press\r\n"
//				+ "1) Dedza\r\n"
//				+ "2) Dowa \r\n"
//				+ "3) Kasungu\r\n"
//				+ "4) Lilongwe\r\n"
//				+ "5) Mchinji\r\n"
//				+ "6) Nkhotakota\r\n"
//				+ "7) Ntcheu\r\n"
//				+ "8) Ntchisi\r\n"
//				+ "9) Salima "));if(surveyId==null )
//		questions.add(new Question(" Chonde sankhani boma lomwe mukukhala. \r\n"
//				+ "Sindikizani 1 ngati ndi Chitipa\r\n"
//				+ "Sindikizani 2 ngati ndi Karonga\r\n"
//				+ "Sindikizani 3 ngati ndi Likoma\r\n"
//				+ "Sindikizani 4 ngati ndi Mzimba\r\n"
//				+ "Sindikizani 5 ngati ndi Nkhatabay\r\n"
//				+ "Sindikizani 6 ngati ndi Rumphi   ",
//				"numeric",surveyId, new Date(),
//				"Please select the district where you live? Press\r\n"
//				+ "1) Chitipa\r\n"
//				+ "2) Karonga\r\n"
//				+ "3) Likoma\r\n"
//				+ "4) Mzimba\r\n"
//				+ "5) Nkhata Bay\r\n"
//				+ "6) Rumphi"));if(surveyId==null )
//		questions.add(new Question("Chonde sankhani boma lomwe mukukhala. \r\n"
//				+ "Sindikizani 1 ngati ndi Balaka\r\n"
//				+ "Sindikizani 2 ngati ndi Blantyre\r\n"
//				+ "Sindikizani 3 ngati ndi Chikwawa\r\n"
//				+ "Sindikizani 4 ngati ndi Chiradzulu\r\n"
//				+ "Sindikizani 5 ngati ndi Machinga\r\n"
//				+ "Sindikizani 6 ngati ndi Mangochi\r\n"
//				+ "Sindikizani 7 ngati ndi Mulanje\r\n"
//				+ "Sindikizani 8 ngati ndi Mwanza\r\n"
//				+ "Sindikizani 9 ngati ndi Nsanje                                                                                                                 Sindikizani 10 ngati ndi Thyolo\r\n"
//				+ "Sindikizani 11 ngati ndi Phalombe                                                                                                               Sindikizani 12 ngati ndi Zomba\r\n"
//				+ "Sindikizani 13 ngati ndi  Neno    ",
//				"numeric",surveyId, new Date(),
//				"Please select the district where you live? Press\r\n"
//				+ "1) Balaka\r\n"
//				+ "2) Blantyre\r\n"
//				+ "3) Chikwawa\r\n"
//				+ "4) Chiradzulu\r\n"
//				+ "5) Machinga\r\n"
//				+ "6) Mangochi\r\n"
//				+ "7) Mulanje\r\n"
//				+ "8) Mwanza\r\n"
//				+ "9) Nsanje\r\n"
//				+ "10) Thyolo\r\n"
//				+ "11) Phalombe\r\n"
//				+ "12) Zomba\r\n"
//				+ "13) Neno"));
		return questions;
	}
}
