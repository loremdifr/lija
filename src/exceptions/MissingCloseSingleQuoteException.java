package exceptions;

public class MissingCloseSingleQuoteException extends SyntaxErrorException{

	public MissingCloseSingleQuoteException(){
		super("This single quote (') is not closed.");
	}

}
