package exceptions;

public class MissingCloseDoubleQuoteException extends SyntaxErrorException{

	public MissingCloseDoubleQuoteException(){
		super("This double quote (\") is not closed.");
	}

}
