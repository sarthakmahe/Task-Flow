package in.sarthak.exception;

public class UsernameAlreadyExistsException extends RuntimeException {
	public UsernameAlreadyExistsException() {
		super("That username is already in use");
	}
}
