package exceptions;

import tokenization.SourcePos;
import tokenization.SourceSpan;
import types.Env;

abstract public class BaseException extends RuntimeException{

	private final SourceSpan span;

	public BaseException(
		String message,
		SourceSpan span
	){
		super(message);
		this.span = span;
	}

	public SourceSpan span() { return span; }

	@Override
	public abstract String toString();

}
