package com.dure.imonitor.getinvolved.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getinvolved.dto.ServiceSectionDTO;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "service_section")
public class ServiceSection extends BaseDocument {

    @Transient
    public static final String SEQUENCE_NAME = "service_section_sequence";
    
    @Transient
    public static final String SERVICE_SECTION_ID_SEQUENCE_NAME = "service_section_id_sequence";
    
    
    @Id
    @Indexed(unique = true)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Indexed
    private String communityId;
    
    @Indexed
    private Long languageId;
    
    @Indexed
    private Long serviceId;
    
    @Indexed
    private Long sectionId;
    
    private String name;
    
    private String description;
    
    private Boolean isActive = Boolean.TRUE;
    
    private Boolean attachmentFlag = Boolean.FALSE;
    
    private Boolean sectionNameVisible = Boolean.FALSE;
    
    public ServiceSectionDTO getServiceSectionDTO() {
        return new ServiceSectionDTO(id, communityId, languageId, serviceId,sectionId, name, description, isActive,attachmentFlag,sectionNameVisible,createdDate, lastModifiedDate, createdBy, lastModifiedBy);
    }

	public ServiceSection(Long id, @NotBlank @Size(max = 20) String communityId, Long languageId, Long serviceId,
			Long sectionId, String name, String description, Boolean isActive, Boolean attachmentFlag,
			Boolean sectionNameVisible,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.languageId = languageId;
		this.serviceId = serviceId;
		this.sectionId = sectionId;
		this.name = name;
		this.description = description;
		this.isActive = isActive;
		this.attachmentFlag = attachmentFlag;
		this.sectionNameVisible = sectionNameVisible;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	public ServiceSection() {
		
	}

	

	

	
    
    

}

