package com.dure.imonitor.getinvolved.model;

import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getinvolved.dto.MasterServiceDTO;
import com.dure.imonitor.getinvolved.pojo.Location;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Document(collection = "master_service")
@AllArgsConstructor
public class MasterService extends BaseDocument {

    @Transient
    public static final String SEQUENCE_NAME = "master_service_sequence";
    
    @Transient
    public static final String SERVICE_ID_SEQUENCE_NAME = "service_id_sequence";

    @Id
    @Indexed(unique = true)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Indexed
    private String communityId;

    @Indexed
    private Long serviceId;

    @Indexed
    private Long languageId;
    
    private String name;
    
    private String description;
    
    private String status;
    
    private String channelType;
    
    private Location location;
    
    private String iconUrl;
    
    private Boolean isActive = Boolean.TRUE;
    
    private Long sequenceId;
    
    private Boolean isResponseLock = Boolean.TRUE;
    
    private Long timeValue;
    
    private String timeUnit;
    
	private String managingStatus = "Open";
    
	private Boolean isTransferEnabled = Boolean.FALSE;
	
	private Boolean isSectionEnabled = Boolean.FALSE;
	
	private String orientationLevel;
	
	private Boolean isAIspecific = Boolean.FALSE;
	
    private Boolean isImageCapture = Boolean.TRUE;
	
	private Boolean isCameraCapture = Boolean.TRUE;
	
	private Boolean isVideoCapture = Boolean.TRUE;
	
	private Boolean isAudioCapture = Boolean.TRUE;
	
	private String serviceInfo;
	
	private Boolean communityService = Boolean.FALSE;
	
	private Boolean isMapLegendsDynamic = Boolean.FALSE;
    
	private Map<String,Integer> mapLegendInfo;
	
	private List<String> audioURL;
	
	private Boolean visibleOnApp = Boolean.TRUE;
	
	private Boolean isPopUpEnable = Boolean.FALSE;
	
	//new flags 
	private Boolean isPopUpEnableForQues = Boolean.FALSE;
	
    private Boolean specialService = Boolean.FALSE;// Special Service
    
    private String iconUrlMobile;
	
    private String colourCode;
    
    private List<RegistrationInfoFilter> registrationInfoFilter;
	
	private UserRegistrationQuestionOptionData userRegistrationFilterData;
	
	public MasterServiceDTO getMasterServiceDTO() {
        return new MasterServiceDTO(id, communityId, serviceId, languageId, name, description, status, channelType, location, 
        		iconUrl, isActive, sequenceId, isTransferEnabled,isSectionEnabled,orientationLevel,isAIspecific,serviceInfo,communityService,isMapLegendsDynamic,mapLegendInfo,createdDate, lastModifiedDate, createdBy, lastModifiedBy,audioURL,
        		visibleOnApp,isPopUpEnable,isPopUpEnableForQues,specialService,colourCode,iconUrlMobile,registrationInfoFilter,userRegistrationFilterData);
    }

	public MasterService(Long id, String communityId, Long serviceId, Long languageId,
			String name, String description, String status, String channelType, Location location, String iconUrl,
			Boolean isActive, Long sequenceId,String serviceInfo,Boolean communityService,List<String> audioURL,Boolean visibleOnApp,Boolean isPopUpEnable) {
		this.id = id;
		this.communityId = communityId;
		this.serviceId = serviceId;
		this.languageId = languageId;
		this.name = name;
		this.description = description;
		this.status = status;
		this.channelType = channelType;
		this.location = location;
		this.iconUrl = iconUrl;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.serviceInfo = serviceInfo;
		this.communityService = communityService;
		this.audioURL = audioURL;
		this.visibleOnApp = visibleOnApp;
		this.isPopUpEnable = isPopUpEnable;
		
	}

	public MasterService(Long id, @NotBlank @Size(max = 20) String communityId, Long serviceId, Long languageId,
			String name, String description, String status, String channelType, Location location, String iconUrl,
			Boolean isActive, Long sequenceId, Boolean isResponseLock, Long timeValue,String serviceInfo,Boolean communityService,List<String> audioURL,Boolean visibleOnApp,
			Boolean isPopUpEnable) {
		this.id = id;
		this.communityId = communityId;
		this.serviceId = serviceId;
		this.languageId = languageId;
		this.name = name;
		this.description = description;
		this.status = status;
		this.channelType = channelType;
		this.location = location;
		this.iconUrl = iconUrl;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.isResponseLock = isResponseLock;
		this.timeValue = timeValue;
		this.serviceInfo= serviceInfo;
		this.communityService = communityService;
		this.audioURL = audioURL;
		this.visibleOnApp = visibleOnApp;
		this.isPopUpEnable = isPopUpEnable;
	}

	
	public MasterService() {
		
	}
	
}
