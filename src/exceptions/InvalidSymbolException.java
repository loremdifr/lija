package exceptions;

import tokenization.SourcePos;
import tokenization.SourceSpan;

public class InvalidSymbolException extends BaseException{

	public InvalidSymbolException(
		SourceSpan span
	){
		super("This symbol does not exist.", span);
	}

	@Override
	public String toString(){
		return "Invalid Symbol";
	}
}
