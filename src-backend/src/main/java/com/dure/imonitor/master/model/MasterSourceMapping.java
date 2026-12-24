package com.dure.imonitor.master.model;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import net.sf.json.JSONObject;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Document(collection = "master_source_mapping")
public class MasterSourceMapping {
    @Id
    @Indexed
    private String id;
    private String communityId;
    private String type;
    private Integer total;
    private List<JSONObject> survey;
    private List<JSONObject> service;
    private List<JSONObject> cms;
    private LocalDateTime createdDate;
    private LocalDateTime updateDate;
    private String updatedBy;
}
