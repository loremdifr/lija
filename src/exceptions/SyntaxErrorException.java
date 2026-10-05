package exceptions;

import tokenization.SourceSpan;

public class SyntaxErrorException extends BaseException{

	public SyntaxErrorException(
		String message,
		SourceSpan span
	){
		super(message, span);
	}

	@Override
	public String toString(){
		return "Syntax Error";
	}

}
