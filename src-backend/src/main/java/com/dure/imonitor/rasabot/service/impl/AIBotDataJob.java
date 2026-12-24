package com.dure.imonitor.rasabot.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import com.dure.imonitor.core.dto.MailUtilityDTO;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.SendGridMailUtility;
import com.dure.imonitor.rasabot.model.BotDatabaseDetails;
import com.dure.imonitor.rasabot.model.RasaChatDetails;
import com.dure.imonitor.rasabot.model.RasaConversations;
import com.dure.imonitor.rasabot.repos.BotDatabaseDetailsRepository;
import com.dure.imonitor.rasabot.repos.RasaConversationsRepository;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

@Service
public class AIBotDataJob {
	
	Logger logger = LoggerFactory.getLogger(AIBotDataJob.class);
	
	@Autowired
	 BotDatabaseDetailsRepository botDatabaseDetailsRepository;
	
	@Autowired
	RasaConversationsRepository rasaConversationsRepository;
	
	@Value("${email.aijob.subject:null}")
	private String subject;

	@Value("${email.servernotification.from:null}")
	private String mailFrom;

	@Value("${email.servernotification.footer:null}")
	private String mailFooter;

	@Value("${email.aijob.body:null}")
	private String mailBody;
	
	@Value("${email.aijob.to:null}")
	private String mailTo;
	
	@Value("${email.aijob.cc:null}")
	private String mailCC;
	
	@Autowired
	private SendGridMailUtility sendgridMailUtility;
/*	 
    @Scheduled(cron = "0 0 23 * * ?")
	public void jobtriggerForAIBotDataExport() {
		try {
			botConversationsFetch(null,Boolean.TRUE);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}*/
	
	public void botConversationsFetch(String communityId, Boolean sendEmail) {
		
		logger.info("AIBotDataJob - Inside botConversationsFetch method");
		MongoClient mongoClient = null;
		
		try {
		List<BotDatabaseDetails> botDetailsList = new ArrayList<BotDatabaseDetails>();
		
		if(communityId != null && botDatabaseDetailsRepository.existsByCommunityId(communityId)) {
			
			BotDatabaseDetails botDatabaseDetails = botDatabaseDetailsRepository.findByCommunityId(communityId);
			
			botDetailsList.add(botDatabaseDetails);
		}else {
			 botDetailsList = botDatabaseDetailsRepository.findByIsactive(Boolean.TRUE);
		}
		List<RasaConversations> conversationsList = new ArrayList<RasaConversations>();
		
		for(BotDatabaseDetails botDatabaseDetails : botDetailsList) {
			
			if(!"Global".equalsIgnoreCase(botDatabaseDetails.getCommunityId())) {
					
				mongoClient = MongoClients.create(botDatabaseDetails.getDatabaseURL());
				MongoOperations mongoOperations = new MongoTemplate(mongoClient,botDatabaseDetails.getDatabaseName());
				List<RasaChatDetails> botConversationList = new ArrayList<RasaChatDetails>();		
				botConversationList = mongoOperations.findAll(RasaChatDetails.class,botDatabaseDetails.getCollectionName());
						
				for(RasaChatDetails rasaChatDetails : botConversationList) {
					RasaConversations rasaConversations = new RasaConversations(rasaChatDetails.get_id(),rasaChatDetails.getSenderId(),rasaChatDetails.getCommunityId(),
							rasaChatDetails.getActive_loop(),rasaChatDetails.getFollowup_action(),rasaChatDetails.getLatest_action_name(),
							rasaChatDetails.getLatest_event_time(),rasaChatDetails.getLatest_input_channel(),rasaChatDetails.getPaused(),rasaChatDetails.getEvents());
					
					rasaConversations.setCommunityId(botDatabaseDetails.getCommunityId());
					rasaConversations.setDate(new Date());
					conversationsList.add(rasaConversations);
					
				}
			
				mongoClient.close();
			}
		}
		rasaConversationsRepository.saveAll(conversationsList);

		}catch (BaseException e) {
			e.printStackTrace();
			throw e;

		} catch (Exception e) {
			e.printStackTrace();
			throw new InternalServerException();
		}finally {
			if(mongoClient !=  null)
				mongoClient.close();
			if(sendEmail)
				sendMail();
		}
	}

	
	private void sendMail() {

		try {
			
			
			String body = mailBody.replace("{1}",CommonUtils.getCurrentDate().toString())
					+ mailFooter;
			
			MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, mailTo, mailCC,
					subject, body);
		
			
			sendgridMailUtility.sendEmail(mailUtilityDTO);
			
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			e.printStackTrace();
		}
	}
}



