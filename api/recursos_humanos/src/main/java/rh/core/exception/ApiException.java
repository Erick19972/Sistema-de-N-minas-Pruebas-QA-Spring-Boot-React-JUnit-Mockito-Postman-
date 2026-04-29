package rh.core.exception;

import lombok.Getter;

public class ApiException extends RuntimeException {

	@Getter
	private ErrorResponse errorResponse;

	public ApiException(String message) {		
		super(message);		
		ErrorResponse errorResponse = new ErrorResponse();
		errorResponse.setError("ERROR");
		errorResponse.setMessage(message);
                this.errorResponse = errorResponse;
	}	

	public ApiException(String error, String message) {
		super(message);
		ErrorResponse errorResponse = new ErrorResponse();
		errorResponse.setError(error);
		errorResponse.setMessage(message);
                this.errorResponse = errorResponse;
	}

	public ApiException(ErrorResponse errorResponse) {
		super(errorResponse.getMessage());		
		this.errorResponse = errorResponse;
	}
	
	public ApiException(String message, Throwable throwable) {
		super(throwable);		
		ErrorResponse errorResponse = new ErrorResponse();
		errorResponse.setError("ERROR");
		errorResponse.setMessage(message);
                this.errorResponse = errorResponse;
	}	
	
}
