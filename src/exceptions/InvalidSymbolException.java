package exceptions;

import tokenization.SourcePos;
import types.LispSymbolType;

public class InvalidSymbolException extends SyntaxErrorException{

	public InvalidSymbolException(
		SourcePos from,
		SourcePos to
	){
		super("Invalid symbol", from, to);
	}
}
