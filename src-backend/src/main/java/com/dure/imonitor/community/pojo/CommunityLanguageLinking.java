package com.dure.imonitor.community.pojo;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class CommunityLanguageLinking {
	
	  private Long languageId = Constants.DEFAULT_LANGUAGE_ID; 
	  private String languageName = Constants.DEFAULT_LANGUAGE_NAME; 
	  private String locale =Constants.DEFAULT_LOCALE; 
	  private String iconUrl;
	  private Boolean isDefault = Boolean.TRUE;
	  private Boolean isBotEnabled = Boolean.FALSE;
	  private Boolean isVoiceBotEnabled = Boolean.FALSE;
	  private Boolean isRasaBotEnabled = Boolean.FALSE;
	  private String rasaBotLanguageUrls;
	  private String genderAsPerLanguageForRasaBot;
	  private String defaultGenderForRasaBot;
	  private Boolean isWhatsAppBotEnabled = Boolean.FALSE;
	  private String whatsAppBotUrls;
	  
}
