package exceptions;

import tokenization.SourceSpan;

public class MissingCloseSingleQuoteException extends SyntaxErrorException{

	public MissingCloseSingleQuoteException(SourceSpan span){
		super("This single quote (') is not closed.", span);
	}

}
