package com.dure.imonitor.community.response;

import java.util.ArrayList;
import java.util.List;

import com.dure.imonitor.community.pojo.ChannelDetails;
import com.dure.imonitor.community.pojo.CmsDetailsForChannel;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.pojo.ServiceDetailsForChannel;
import com.dure.imonitor.community.pojo.SurveyDetailsForChannel;
import com.dure.imonitor.community.pojo.VASConfigDetails;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCommunityChannelConfigurationResponse {

	private Long id;

	private String communityId;
	
	private String configurationType;

	private List<ChannelDetails> channelDetails;
	
	private Boolean isBotEnable = Boolean.TRUE;
	
	private Boolean isRasaBotEnabled = Boolean.TRUE;

	private Boolean isVoiceBotEnabled = Boolean.TRUE;
	
	private Boolean isBotEnabled = Boolean.FALSE;
	
    private List<CommunityLanguageLinking> voiceBotEnabledLanguages;

	private List<CmsDetailsForChannel> cmsDetailsForChannel;

	private List<ServiceDetailsForChannel> serviceDetailsForChannel;

	private List<SurveyDetailsForChannel> surveyDetailsForChannel;
	
	private Boolean isActive = Boolean.TRUE;
	
	private List<VASConfigDetails> vasConfigDetails = new ArrayList<VASConfigDetails>();
	
	private List<ChannelDetails> rasaChannelDetails;
	
	private String botName;

	public GetCommunityChannelConfigurationResponse() {
	}
}