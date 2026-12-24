package com.dure.imonitor.user.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserUploadResult {
    private int rowNumber;
    private String userName;
    private String roleName;
    private Long userId;
    private boolean success;
    private String errorMessage;
}
