package com.dure.imonitor.community.response;

import java.util.List;

import com.dure.imonitor.community.pojo.ChannelDetails;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetChannelListByCommunityIdResponse {


    private String communityId;
    
    private List<ChannelDetails> channelDetails;
    
    private Boolean isVoiceBotEnabled;
    
    private List<CommunityLanguageLinking> voiceBotEnabledLanguages;

}
