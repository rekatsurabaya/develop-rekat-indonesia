package com.dure.imonitor.community.request;

import java.util.ArrayList;
import java.util.List;

import com.dure.imonitor.community.pojo.ChannelDetails;
import com.dure.imonitor.community.pojo.CmsDetailsForChannel;
import com.dure.imonitor.community.pojo.ServiceDetailsForChannel;
import com.dure.imonitor.community.pojo.SurveyDetailsForChannel;
import com.dure.imonitor.community.pojo.VASConfigDetails;

import lombok.Data;

@Data
public class SaveCommunityChannelConfigurationRequest {

    private String communityId;
    
    private String configurationType;
    
    private List<ChannelDetails> channelDetails;

    private List<Long> languagesForVoiceBot;
    
    private List<String> languageUrlsForRasaBot;
    
    private List<String> genderAsPerLanguageForRasaBot;
    
    private Boolean isRasaBotEnabled ;

    private Boolean isVoiceBotEnabled ;
    
    private Boolean isBotEnabled;
    
    private List<CmsDetailsForChannel> cmsDetails;
    
    private List<ServiceDetailsForChannel> serviceDetails;
    
    private List<SurveyDetailsForChannel> surveyDetails;
    
    private List<VASConfigDetails> vasConfigDetails = new ArrayList<VASConfigDetails>();
    
    private List<ChannelDetails> rasaChannelDetails;
    
    private String botName;
    
	private Boolean isWhatsAppBotEnabled;	

    private List<String> whatsAppBotUrls;

}
