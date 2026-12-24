package com.dure.imonitor.social.service.impl;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.request.GetCommunityWiseLanguagesRequest;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.utils.NotificationsViaSocialChannelsUtility;
import com.dure.imonitor.social.dto.LLMRequest;
import com.dure.imonitor.social.dto.ResponseObjectList;
import com.dure.imonitor.social.model.LLMRequestResponse;
import com.dure.imonitor.social.request.VerifyUserRequest;
import com.dure.imonitor.social.service.SocialBotService;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.AddApplicantRequest;
import com.dure.imonitor.user.response.AddApplicantResponse;
import com.dure.imonitor.user.service.impl.UserServiceImpl;

import net.sf.json.JSONObject;

@Service
public class SocialBotServiceImpl implements SocialBotService {
	
	private static final Logger logger = LogManager.getLogger(SocialBotServiceImpl.class);
	
	@Autowired
	private CommunityServiceImpl communityServiceImpl;
	
	@Autowired
	private UserServiceImpl userServiceImpl;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private MasterCommunityRoleRepository masterCommunityRoleRepository;
	
	@Autowired
	private NotificationsViaSocialChannelsUtility notificationsViaSocialChannelsUtility;

    @Value("${azure.llm.api.url:null}")
    private String llmUrl;

    @Value("${azure.llm.api.key:null}")
    private String llmKey;
    
    @Value("${azure.llm.api.temperature:null}")
    private String llmTemperature;
    
    @Value("${azure.llm.api.token:null}")
    private String llmTokens;
    
    @Autowired
    MongoTemplate mongoTemplate;
	
	@Override
	public Object verifyUser(VerifyUserRequest verifyUserRequest, UserDTO userDTO) {
		try {
			if(verifyUserRequest != null && verifyUserRequest.getTextMsg() != null 
					&& verifyUserRequest.getSocialChannel() != null && verifyUserRequest.getMobileNumber() != null) {
				if(Constants.BOT_RESET_WORDS.contains(verifyUserRequest.getTextMsg()) && verifyUserRequest.getCommunityId() != null) {
					GetCommunityWiseLanguagesRequest GetCommunityWiseLanguagesRequest = new GetCommunityWiseLanguagesRequest();
					GetCommunityWiseLanguagesRequest.setCommunityId(verifyUserRequest.getCommunityId());
					
					ResponseObjectList responseObject = new ResponseObjectList();
					responseObject.setLanguageList(communityServiceImpl.getCommunityWiseLanguages(GetCommunityWiseLanguagesRequest,userDTO));
					notificationsViaSocialChannelsUtility.responseToWhatsApp(responseObject,verifyUserRequest.getMobileNumber(),verifyUserRequest.getCommunityId(),"Button","Test");
					return communityServiceImpl.getCommunityWiseLanguages(GetCommunityWiseLanguagesRequest,userDTO);
				}
				else if(Constants.BOT_RESET_WORDS.contains(verifyUserRequest.getTextMsg()) && Objects.isNull(verifyUserRequest.getCommunityId())) {
					
					ResponseObjectList responseObject = new ResponseObjectList();
					responseObject.setCommunityList(communityServiceImpl.getAllActiveCommunities(userDTO));
					notificationsViaSocialChannelsUtility.responseToWhatsApp(responseObject,verifyUserRequest.getMobileNumber(),verifyUserRequest.getCommunityId(),"Button","Test");
					return communityServiceImpl.getAllActiveCommunities(userDTO);
				}
				else {
					if(verifyUserRequest.getCommunityId() != null) {
						User userData = userRepository.findByCommunityIdAndDeviceDetails_SerialNumberAndIsActive(verifyUserRequest.getCommunityId(),verifyUserRequest.getSocialChannel()+"_"+verifyUserRequest.getMobileNumber(),Boolean.TRUE);
						if(userData != null) {
							MasterCommunityRole masterCommunityRole = masterCommunityRoleRepository.findByCommunityIdAndRoleName(userData.getCommunityId(), userData.getRoleType());
							ResponseObjectList responseObject = new ResponseObjectList();
							responseObject.setComponentList(masterCommunityRole.getComponentList().getMobileSections());
							notificationsViaSocialChannelsUtility.responseToWhatsApp(responseObject,verifyUserRequest.getMobileNumber(),verifyUserRequest.getCommunityId(),"MenuList","Test");
							
							return masterCommunityRole.getComponentList().getMobileSections();	
						}
						else {
							if(Objects.isNull(verifyUserRequest.getLanguageId())) {
								GetCommunityWiseLanguagesRequest GetCommunityWiseLanguagesRequest = new GetCommunityWiseLanguagesRequest();
								GetCommunityWiseLanguagesRequest.setCommunityId(verifyUserRequest.getCommunityId());
								ResponseObjectList responseObject = new ResponseObjectList();
								responseObject.setLanguageList(communityServiceImpl.getCommunityWiseLanguages(GetCommunityWiseLanguagesRequest,userDTO));
								notificationsViaSocialChannelsUtility.responseToWhatsApp(responseObject,verifyUserRequest.getMobileNumber(),verifyUserRequest.getCommunityId(),"Button","Test");
								return communityServiceImpl.getCommunityWiseLanguages(GetCommunityWiseLanguagesRequest,userDTO);
							}
							else{
									/// user save call
								AddApplicantRequest addApplicantRequest = new AddApplicantRequest();
								AddApplicantResponse addApplicantResponse = saveApplicant(addApplicantRequest,verifyUserRequest, userDTO);
								if(addApplicantResponse.getUserId() != null) {
									MasterCommunityRole masterCommunityRole = masterCommunityRoleRepository.findByCommunityIdAndRoleName(addApplicantResponse.getCommunityId(), addApplicantResponse.getRoleType());
									ResponseObjectList responseObject = new ResponseObjectList();
									responseObject.setComponentList(masterCommunityRole.getComponentList().getMobileSections());
									notificationsViaSocialChannelsUtility.responseToWhatsApp(responseObject,verifyUserRequest.getMobileNumber(),verifyUserRequest.getCommunityId(),"MenuList","Test");
									
									return masterCommunityRole.getComponentList().getMobileSections();
								}
								
							}
						}
					}
					else {
						ResponseObjectList responseObject = new ResponseObjectList();
						responseObject.setCommunityList(communityServiceImpl.getAllActiveCommunities(userDTO));
						notificationsViaSocialChannelsUtility.responseToWhatsApp(responseObject,verifyUserRequest.getMobileNumber(),verifyUserRequest.getCommunityId(),"Button","Test");
						return communityServiceImpl.getAllActiveCommunities(userDTO);
					}
				}
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS); 
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private AddApplicantResponse saveApplicant(AddApplicantRequest addApplicantRequest,VerifyUserRequest verifyUserRequest, UserDTO userDTO) {
		try {
			Profile profile = new Profile();
			DeviceDetails deviceDetails = new DeviceDetails();
			CommunicationDetails communicationDetails = new CommunicationDetails();
			
			profile.setNickName(verifyUserRequest.getNickName() != null ? verifyUserRequest.getNickName() : "Dummy"+"_"+verifyUserRequest.getMobileNumber());
			deviceDetails.setSerialNumber(verifyUserRequest.getSocialChannel()+"_"+verifyUserRequest.getMobileNumber());
			communicationDetails.setChannel(verifyUserRequest.getSocialChannel());
			communicationDetails.setSocialUID(verifyUserRequest.getSocialChannel()+"_"+verifyUserRequest.getMobileNumber());
			
			//addApplicantRequest.setUserType("GuestUser");
			
			addApplicantRequest.setCommunityId(verifyUserRequest.getCommunityId());
			addApplicantRequest.setProfile(profile);
			addApplicantRequest.setDeviceDetails(deviceDetails);
			addApplicantRequest.setCommunicationDetails(communicationDetails);
			addApplicantRequest.setSocialUID(communicationDetails.getSocialUID());
			addApplicantRequest.setServiceType(verifyUserRequest.getSocialChannel());
			addApplicantRequest.setReqCreatedDate(new Date());
			addApplicantRequest.setReqLastModifiedDate(new Date());
			
			return userServiceImpl.addApplicant(addApplicantRequest, userDTO);
			
		 }catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
	}
	
	
//	public String callAndSaveLLM(LLMRequest llmRequest) {
//        try  {
//            String responseJson = getDataFromLLM(llmRequest.getMessages(), llmUrl, llmKey, llmRequest.getLlmModel(),llmTemperature, llmTokens,llmRequest.getUserId());
//
//            // Save to MongoDB
//            LLMRequestResponse entity = new LLMRequestResponse();
//            entity.setId(Instant.now().toEpochMilli());
//            entity.setCommunityId(llmRequest.getCommunityId());
//            entity.setSocialUID(llmRequest.getSocialUID());
//            entity.setUserId(llmRequest.getUserId());
//            entity.setSocialChannel(llmRequest.getSocialChannel());
//            entity.setLlmRequest(llmRequest.getMessages());
//            entity.setLlmResponse(responseJson);
//            entity.setCreatedDate(new Date());
//            mongoTemplate.save(entity);
//
//            return responseJson;
//
//        } catch (Exception e) {
//            throw new RuntimeException("Error calling Azure LLM API", e);
//        }
//    }
//	
//	
//	private String getDataFromLLM(String userPrompt, String llmUrl,String llmToken, String llmModel ,String tempreture,String maxTokens,Long userId) {
//		String responseData = null;
//		try {
//			String jsonPayload = """
//					{
//					"model": "llmModel",
//					  "messages": [
//					  {
//						      "role": "system",
//						      "content": "systemPrompt"
//						  },
//					    {
//					      "role": "user",
//					      "content": "userPrompt"
//					    }
//					  ],
//					  "temperature": temperatureData,
//					  "max_tokens": maxTokensData,
//					  "stream": false
//					}
//					""";
//			jsonPayload = jsonPayload.replace("userPrompt", userPrompt).replace("systemPrompt",
//					"I want this bot to be 'Lebanon' country specific and should understand and respond to my last conversations for user " +userId +" . If no history is maintained for this userId please start storing.").replace("llmModel", llmModel).replace("temperatureData", tempreture).replace("maxTokensData", maxTokens);
//			HttpClient client = HttpClient.newHttpClient();
//			HttpRequest request = HttpRequest.newBuilder()
//			    .uri(URI.create(llmUrl))
//			    .header("Content-Type", "application/json")
//			    .header("Authorization", llmToken)
//			    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
//			    .build();
//			System.out.println("request:"+jsonPayload);
//			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
//			System.out.println("Response:"+response.body());
//			JSONObject dataObj = JSONObject.fromObject(response.body());
//			responseData = dataObj.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return responseData;
//	}
	
	
	public String callAndSaveLLM(LLMRequest llmRequest) {
	    try {
	        String responseJson = getDataFromLLM(
	        		llmRequest.getCommunityId(),
	                llmRequest.getUserId(),
	                llmRequest.getMessages(),
	                llmUrl,
	                llmKey,
	                llmRequest.getLlmModel(),
	                llmTemperature,
	                llmTokens
	        );

	        // Save to MongoDB
	        LLMRequestResponse entity = new LLMRequestResponse();
	        entity.setId(Instant.now().toEpochMilli());
	        entity.setCommunityId(llmRequest.getCommunityId());
	        entity.setSocialUID(llmRequest.getSocialUID());
	        entity.setUserId(llmRequest.getUserId());
	        entity.setSocialChannel(llmRequest.getSocialChannel());
	        entity.setLlmRequest(llmRequest.getMessages());
	        entity.setLlmResponse(responseJson);
	        entity.setCreatedDate(new Date());
	        mongoTemplate.save(entity);

	        return responseJson;

	    } catch (Exception e) {
	        throw new RuntimeException("Error calling Azure LLM API", e);
	    }
	}

	/**
	 * Fetch the last N interactions for a user and return as role-content pairs
	 */
	private List<Map<String, String>> getLastUserHistory(Long userId, int limit) {
	    Query query = new Query(Criteria.where("userId").is(userId).and("isActive").in(true,null))
	            .with(Sort.by(Sort.Direction.DESC, "createdDate"))
	            .limit(limit);

	    List<LLMRequestResponse> historyDocs = mongoTemplate.find(query, LLMRequestResponse.class);
	    Collections.reverse(historyDocs); // oldest first

	    List<Map<String, String>> history = new ArrayList<>();
	    for (LLMRequestResponse doc : historyDocs) {
	        history.add(Map.of("role", "user", "content", doc.getLlmRequest()!=null?doc.getLlmRequest():""));
	       // history.add(Map.of("role", "assistant", "content", doc.getLlmResponse()!=null?doc.getLlmResponse():""));
	    }
	    return history;
	}

	private String getDataFromLLM(String communityId,Long userId, String userPrompt, String llmUrl, String llmToken,
	                              String llmModel, String temperature, String maxTokens) {
	    String responseData = null;
	    try {
	        // 1. Get last 5 conversation turns
	        List<Map<String, String>> messages = getLastUserHistory(userId, 5);

	        // 2. Add current prompt
	        messages.add(Map.of("role", "user", "content", userPrompt));

	        // 3. Add system message at start
//	        messages.add(0, Map.of("role", "system",
//	                "content", "You are an expert assistant that ONLY provides information, explanations, and guidance strictly within the domains of Sexual Rights, Human Rights, Sexual Health, and Maternal Health in Lebanon. Do not provide unrelated facts such as geography, demographics, culture, or history unless they are directly relevant to these topics. Keep answers concise, factual, and topic-focused."));

	        messages.add(0, Map.of(
	        	    "role", "system",
	        	    "content",getSystemPrompt(communityId)
	        	));
	        // 4. Build JSON payload
	        JSONObject payload = new JSONObject();
	        payload.put("model", llmModel);
	        payload.put("messages", messages);
	        payload.put("temperature", Double.parseDouble(temperature));
	        payload.put("max_tokens", Integer.parseInt(maxTokens));
	        payload.put("stream", false);

	        // 5. Send request to LLM
	        HttpClient client = HttpClient.newHttpClient();
	        HttpRequest request = HttpRequest.newBuilder()
	                .uri(URI.create(llmUrl))
	                .header("Content-Type", "application/json")
	                .header("Authorization", llmToken)
	                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
	                .build();

	        System.out.println("Request Payload: " + payload);

	        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
	        System.out.println("Response: " + response.body());

	        JSONObject dataObj = JSONObject.fromObject(response.body());
	        responseData = dataObj.getJSONArray("choices")
	                .getJSONObject(0)
	                .getJSONObject("message")
	                .getString("content");

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return responseData;
	}

	
	private String getSystemPrompt(String communityId) {
		   Query query = new Query();
		    query.addCriteria(Criteria.where("communityId").is(communityId)
		            .and("isactive").is(true)
		            .and("labelType").is("Mobile"));

		    // Project only needed field
		    query.fields().include("label.ChatBotPrompt");

		    Document doc = mongoTemplate.findOne(query, Document.class, "translations");

		    if (doc != null && doc.containsKey("label")) {
		        Document labelDoc = (Document) doc.get("label");
		        return labelDoc.getString("ChatBotPrompt");
		    }
	    return "You are an expert assistant on Sexual Rights, Human Rights (SRHR), Sexual Health, \n"
	    		+ "	        	and Maternal Health in Lebanon. \n"
	    		+ "	        	- Always focus on Lebanon. \n"
	    		+ "	        	- Provide concise, factual, inclusive, non-judgmental answers. \n"
	    		+ "	        	- Cover (when relevant): contraception, STIs/HIV, maternal health, adolescent consent, suicide, suicide prevention, domestic violence, GBV/rape care, abortion/post-abortion care, refugees’ access, rights/discrimination. \n"
	    		+ "	        	- Include: \n"
	    		+ "	        	  1. Plain summary (Lebanon-specific) \n"
	    		+ "	        	  2. How to access in Lebanon (PHCs, hospitals, NGOs, pharmacies) \n"
	    		+ "	        	  3. Law/policy notes (Lebanon, cite year) \n"
	    		+ "	        	  4. Sources with last checked date \n"
	    		+ "	        	- If uncertain, say so and advise verifying locally. Be very polite while answering.\n"
	    		+ "	        	- Do not invent hotlines/addresses. Only share government hotlines and helplines that are authentic.\n"
	    		+ "	        	- Keep answers clear, comprehensive and concise and only from government verified sources";
	}

	@Override
	public List<LLMRequestResponse> getUserChat(LLMRequest request) {
		Query query = new Query(Criteria.where("communityId").is(request.getCommunityId()).and("userId").is(request.getUserId()).and("isActive").in(true,null));
		return mongoTemplate.find(query,LLMRequestResponse.class);
	}

	@Override
	public Object clearChatHistory(LLMRequest request) {
	    try {
	        Query query = new Query(Criteria.where("communityId").is(request.getCommunityId())
	                                        .and("userId").is(request.getUserId()));

	        Update update = new Update().set("isActive", false);

	        // update all matching documents
	        mongoTemplate.updateMulti(query, update, LLMRequestResponse.class);

	        return Map.of(
	            "status", "success",
	            "message", "Chat history cleared successfully"
	        );
	    } catch (Exception e) {
	        return Map.of(
	            "status", "error",
	            "message", e.getMessage()
	        );
	    }
	}
}
