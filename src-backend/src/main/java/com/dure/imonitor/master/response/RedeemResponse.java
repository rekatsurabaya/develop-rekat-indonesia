
package com.dure.imonitor.master.response;

import java.util.Date;

import lombok.Data;

@Data
public class RedeemResponse {

	    private String component;
	    private String msgid;
	    private Long points;
	    private Date timestamp;
	    private Long userid;
}
