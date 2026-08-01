package in.co.princesingh.athlyx.userprofile.exception;

public class UserProfileNotFoundException extends RuntimeException {
	
    public UserProfileNotFoundException(String username) {
        super("Profile not found for username: " + username);        
    }
    
}
