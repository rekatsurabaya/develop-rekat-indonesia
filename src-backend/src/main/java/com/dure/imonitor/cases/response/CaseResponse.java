package com.dure.imonitor.cases.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaseResponse {

	private Long adminunread;
    private String avatarurl;
    private String chatType;
    private String content;
    private String fbuid;
    private String key;
    private String name;
    private String systemuid;
    private Long timestamp;
    private String type;
    private Long userid;
    private String usertype;
}
