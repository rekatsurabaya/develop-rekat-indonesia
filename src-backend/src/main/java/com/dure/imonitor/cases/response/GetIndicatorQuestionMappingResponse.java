package com.dure.imonitor.cases.response;

import java.io.Serializable;

import com.dure.imonitor.cases.model.IndicatorQuestionLinking;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetIndicatorQuestionMappingResponse implements Serializable {
	private IndicatorQuestionLinking indicatorQuestionLinking;
}
