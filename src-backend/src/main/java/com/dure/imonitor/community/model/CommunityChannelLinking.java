package com.dure.imonitor.community.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.ChannelDetails;
import com.dure.imonitor.community.pojo.CmsDetailsForChannel;
import com.dure.imonitor.community.pojo.ServiceDetailsForChannel;
import com.dure.imonitor.community.pojo.SurveyDetailsForChannel;
import com.dure.imonitor.community.pojo.VASConfigDetails;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "community_channelLinking")
public class CommunityChannelLinking extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "communitychannellinking_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	private String communityId;
	
	private String configurationType;

	private List<ChannelDetails> channelDetails;

	private List<Long> languagesForVoiceBot;
	
	private List<String> languageUrlsForRasaBot;
		
	private List<String> genderAsPerLanguageForRasaBot;
	
	private Boolean isRasaBotEnabled = Boolean.FALSE;

	private Boolean isVoiceBotEnabled = Boolean.FALSE;
	
	private Boolean isBotEnabled = Boolean.TRUE;

	private Boolean isActive = Boolean.TRUE;

	private List<CmsDetailsForChannel> cmsDetailsForChannel;

	private List<ServiceDetailsForChannel> serviceDetailsForChannel;

	private List<SurveyDetailsForChannel> surveyDetailsForChannel;
	
	private List<VASConfigDetails> VASConfigDetails= new ArrayList<VASConfigDetails>();
	
	private List<ChannelDetails> rasaChannelDetails;
	
	private String botName;
    
	private Boolean isWhatsAppBotEnabled=Boolean.FALSE;	
	
	private List<String> whatsAppBotUrls;


	public CommunityChannelLinking(Long id, String communityId, List<ChannelDetails> channelDetails,
			List<Long> languagesForVoiceBot,List<String> languageUrlsForRasaBot,List<String> genderAsPerLanguageForRasaBot,Boolean isBotEnabled,Boolean isRasaBotEnabled,Boolean isVoiceBotEnabled, Boolean isActive,List<ChannelDetails> rasaChannelDetails,String botName,Boolean isWhatAppBotEnabled,List<String> whatsAppBotUrls) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.channelDetails = channelDetails;
		this.languagesForVoiceBot = languagesForVoiceBot;
		this.languageUrlsForRasaBot = languageUrlsForRasaBot;
		this.genderAsPerLanguageForRasaBot = genderAsPerLanguageForRasaBot;
		this.isBotEnabled = isBotEnabled;
		this.isRasaBotEnabled = isRasaBotEnabled;
		this.isVoiceBotEnabled = isVoiceBotEnabled;
		this.isActive = isActive;
		this.rasaChannelDetails= rasaChannelDetails;
		this.botName = botName;
		this.whatsAppBotUrls=whatsAppBotUrls;
		this.isWhatsAppBotEnabled=isWhatAppBotEnabled;
	}

	public CommunityChannelLinking(Long id, String communityId, List<ChannelDetails> channelDetails,
			List<Long> languagesForVoiceBot,List<String> languageUrlsForRasaBot,List<String> genderAsPerLanguageForRasaBot,Boolean isBotEnabled,Boolean isRasaBotEnabled, Boolean isVoiceBotEnabled, Boolean isActive,
			List<CmsDetailsForChannel> cmsDetailsForChannel, List<ServiceDetailsForChannel> serviceDetailsForChannel,
			List<SurveyDetailsForChannel> surveyDetailsForChannel, String configurationType, List<ChannelDetails> rasaChannelDetails, String botName,Boolean isWhatsAppBotEnabled,List<String> whatsupBotUrls) {
		this.id = id;
		this.communityId = communityId;
		this.channelDetails = channelDetails;
		this.languagesForVoiceBot = languagesForVoiceBot;
		this.languageUrlsForRasaBot = languageUrlsForRasaBot;
		this.genderAsPerLanguageForRasaBot = genderAsPerLanguageForRasaBot;
		this.isBotEnabled = isBotEnabled;
		this.isRasaBotEnabled = isRasaBotEnabled;
		this.isVoiceBotEnabled = isVoiceBotEnabled;
		this.isActive = isActive;
		this.cmsDetailsForChannel = cmsDetailsForChannel;
		this.serviceDetailsForChannel = serviceDetailsForChannel;
		this.surveyDetailsForChannel = surveyDetailsForChannel;
		this.configurationType = configurationType;
		this.rasaChannelDetails= rasaChannelDetails;
		this.botName = botName;
		this.isWhatsAppBotEnabled=isWhatsAppBotEnabled;
		this.whatsAppBotUrls=whatsAppBotUrls;
	}

	public CommunityChannelLinking(Long id, String communityId) {
		this.id = id;
		this.communityId = communityId;

	}

	

}