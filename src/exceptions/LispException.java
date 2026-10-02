package exceptions;

import tokenization.SourcePos;

abstract public class LispException extends RuntimeException{

	private final SourcePos from;
	private final SourcePos to;

	public LispException(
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
