package exceptions;

import tokenization.SourcePos;

public class MissingCloseParensException extends SyntaxErrorException{

	public MissingCloseParensException(SourcePos from, SourcePos to){
		super("This Parens is not closed.", from, to);
	}

}
