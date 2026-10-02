package exceptions;

import tokenization.SourcePos;

public class SyntaxErrorException extends LispException{

	public SyntaxErrorException(
		String message,
		SourcePos from,
		SourcePos to
	){
		super(message, from, to);
	}

}
