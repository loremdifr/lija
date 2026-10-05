package exceptions;

import tokenization.SourceSpan;

public class MissingCloseParensException extends SyntaxErrorException{

	public MissingCloseParensException(SourceSpan span){
		super("This Parens is not closed.", span);
	}

}
