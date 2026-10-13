package exceptions;

public class SyntaxErrorException extends BaseException{

	public SyntaxErrorException(
		String message
	){
		super(message);
	}

	@Override
	public String toString(){
		return "Syntax Error";
	}

}
