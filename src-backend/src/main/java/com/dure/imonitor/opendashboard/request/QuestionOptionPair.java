package com.dure.imonitor.opendashboard.request;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuestionOptionPair {
    
	private Set<Long> questionIds;
    private Set<String> selectedOptions;
    private Set<Object> selectedValues; // Optional: for display purposes
    
    public QuestionOptionPair(Set<Long> questionIds, Set<String> selectedOptions) {
		this.questionIds = questionIds;
		this.selectedOptions = selectedOptions;
	}
    
    // Helper method to check if valid
    public boolean isValid() {
        return questionIds != null && !questionIds.isEmpty() 
            && selectedOptions != null && !selectedOptions.isEmpty();
    }
    
    // Getters and setters
}
