package com.dure.imonitor.getinvolved.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getinvolved.pojo.Label;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "optionLabelMapping")
public class OptionsLabel extends BaseDocument{
	
	@Transient
    public static final String SEQUENCE_NAME = "id_sequence";
	
	

    @Id
    private Long id;
    
    private String communityId;
    
    @NotNull
    private List<Label> optionName;
    

}
