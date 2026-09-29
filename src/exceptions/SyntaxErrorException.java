package exceptions;

import tokenization.SourcePos;

public class SyntaxErrorException extends RuntimeException{

	private final SourcePos from;
	private final SourcePos to;

	public SyntaxErrorException(
		String message,
		SourcePos from,
		SourcePos to
	){
		super(message);
		this.from = from;
		this.to = to;
	}

	public SourcePos getFrom(){
		return from;
	}

	public SourcePos getTo(){
		return to;
	}

}
