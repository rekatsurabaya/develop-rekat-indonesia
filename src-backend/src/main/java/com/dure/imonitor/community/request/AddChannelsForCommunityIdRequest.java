package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.community.pojo.ChannelDetails;

import lombok.Data;

@Data
public class AddChannelsForCommunityIdRequest {


    private String communityId;
    
    private List<ChannelDetails> channelDetails;

    private List<Long> languagesForVoiceBot;
    
    private List<String> languageUrlsForRasaBot;
    
    private List<String> genderAsPerLanguageForRasaBot;
    
    private Boolean isBotEnabled;
    
    private Boolean isRasaBotEnabled ;

    private Boolean isVoiceBotEnabled ;
    
    private List<ChannelDetails> rasaChannelDetails;
    
    private String botName;
    
	private Boolean isWhatsAppBotEnabled;	

    private List<String> whatsAppBotUrls;
}


