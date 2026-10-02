package exceptions;

import tokenization.SourcePos;

public class InvalidSymbolException extends LispException{

	public InvalidSymbolException(
		SourcePos from,
		SourcePos to
	){
		super("This symbol does not exist.", from, to);
	}
}
