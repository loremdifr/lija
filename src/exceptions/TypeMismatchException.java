package exceptions;

import tokenization.SourceSpan;
import types.BaseType;

public class TypeMismatchException extends BaseException{

	final private Class<?> expected_type;
	final private BaseType received;

	public TypeMismatchException(
		Class<?> expected_type,
		BaseType received,
		SourceSpan span
	){
		super(
			"Expected '%s' type here, got '%s' instead. (%s)".formatted(
				expected_type.getSimpleName(),
				received.getClass().getSimpleName(),
				received.toString()
			),
			span);
		this.expected_type = expected_type;
		this.received = received;
	}

	public TypeMismatchException(
		TypeMismatchException e,
		SourceSpan span
	){
		this(e.expected_type(), e.received(), span);
	}

	public BaseType received(){
		return received;
	}

	public Class<?> expected_type(){
		return expected_type;
	}

	@Override
	public String toString(){
		return "Type Mismatch";
	}
}
