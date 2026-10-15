package exceptions;

import values.Value;

public class TypeMismatchException extends BaseException{

	final private Class<?> expected_type;
	final private Value received;

	public TypeMismatchException(
		Class<?> expected_type,
		Value received
	){
		super(
			"Expected '%s' type here, got '%s' instead. (%s)".formatted(
				expected_type.getSimpleName(),
				received.getClass().getSimpleName(),
				received.toString()
			));
		this.expected_type = expected_type;
		this.received = received;
	}

	public TypeMismatchException(
		TypeMismatchException e
	){
		this(e.expected_type(), e.received());
	}

	public Value received(){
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
