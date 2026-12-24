package com.dure.imonitor.master.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import net.sf.json.JSONObject;

@Data
public class MasterSourceMappingDTO {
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
