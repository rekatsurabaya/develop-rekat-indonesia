package com.dure.imonitor.rasabot.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;



@Data
@Document(collection = "botchitchatdata")
public class Botchitchat extends BaseDocument {
    @Transient
    public static final String SEQUENCE_NAME = "botchitchat_sequence";
    
    @Id
    @Indexed(unique = true)
    private Long id;



   @NotNull
    private String channel;


    private String communityId;
   @NotNull
    private String chat;
    
    @NotNull
    private String timestamp;
    
    private Long userId;
    
    
}