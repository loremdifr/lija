package exceptions;


abstract public class BaseException extends RuntimeException{

	public BaseException(
		String message
	){
		super(message);
	}

	@Override
	public abstract String toString();

}
