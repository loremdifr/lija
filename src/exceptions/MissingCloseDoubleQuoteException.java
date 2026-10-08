package exceptions;

import tokenization.SourceSpan;

public class MissingCloseDoubleQuoteException extends SyntaxErrorException{

	public MissingCloseDoubleQuoteException(SourceSpan span){
		super("This double quote (\") is not closed.", span);
	}

}
