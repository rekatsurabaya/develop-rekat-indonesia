package com.dure.imonitor.master.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExcelErrorDetails {
    private String fieldName;
    private Integer rowNo;
    private String errorDetails;
}
