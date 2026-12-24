package com.dure.imonitor.master.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.master.pojo.ExcelErrorDetails;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Document(collection = "excel_error_logs")
public class ExcelErrorLogs {
    @Id
    @Indexed
    private String id;
    private String fileName;
    private String communityId;
    private Long serviceId;
    private Integer surveyId;
    @JsonFormat(pattern = Constants.DATE_FORMAT)
    protected Date createdDate;
    List<ExcelErrorDetails> error;
}
