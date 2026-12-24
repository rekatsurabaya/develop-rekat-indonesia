package com.dure.imonitor.project.pojo;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignedItem implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long itemId;
	/** SERVICE or SURVEY */
	private String itemType;
}
