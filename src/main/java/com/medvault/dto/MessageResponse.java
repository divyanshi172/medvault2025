package com.medvault.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MessageResponse {
    private String message;

//	public MessageResponse(String string) {
//		// TODO Auto-generated constructor stub
//		this.message=string;
//	}
//

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
    
}