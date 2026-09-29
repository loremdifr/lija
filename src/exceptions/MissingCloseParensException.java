package exceptions;

import tokenization.SourcePos;

public class MissingCloseParensException extends SyntaxErrorException{

	public MissingCloseParensException(SourcePos from, SourcePos to){
		super("Missing close parens", from, to);
	}

}
