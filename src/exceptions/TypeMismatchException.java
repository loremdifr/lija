package exceptions;

import tokenization.SourcePos;
import types.BaseType;

import javax.xml.transform.Source;

public class TypeMismatchException extends LispException{

	final private Class<?> expected_type;
	final private BaseType received;

	public TypeMismatchException(
		Class<?> expected_type,
		BaseType received,
		SourcePos from,
		SourcePos to
	){
		super(
			"Expected '%s' type here, got '%s' instead. (%s)".formatted(
				expected_type.getSimpleName(),
				received.getClass().getSimpleName(),
				received.toString()
			),
			from, to);
		this.expected_type = expected_type;
		this.received = received;
	}

	public TypeMismatchException(
		TypeMismatchException e,
		SourcePos from,
		SourcePos to
	){
		this(e.expected_type(), e.received(), from, to);
	}

	public BaseType received(){
		return received;
	}

	public Class<?> expected_type(){
		return expected_type;
	}
}
