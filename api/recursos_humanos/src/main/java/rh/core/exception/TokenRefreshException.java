package rh.core.exception;

public class TokenRefreshException extends RuntimeException {

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1365286246318970536L;

	public TokenRefreshException(String message) {
		super(message);
	}	
	
	public TokenRefreshException(Throwable arg0) {
		super(arg0);		
	}

    public TokenRefreshException(String token, String message) {
        super(token +" -- "+ message);
    }	

}
