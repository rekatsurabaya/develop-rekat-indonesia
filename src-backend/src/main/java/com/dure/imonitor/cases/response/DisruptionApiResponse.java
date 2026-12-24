package com.dure.imonitor.cases.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DisruptionApiResponse {
    private int status;
    private OverAllDisruptionResponse data;
    private String message;

    public OverAllDisruptionResponse getData() {
        return data;
    }
}
