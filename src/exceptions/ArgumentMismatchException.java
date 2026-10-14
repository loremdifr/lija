package exceptions;
import types.BaseType;

public class ArgumentMismatchException extends SyntaxErrorException{

	private final int arg_index;
	private final Class<? extends BaseType> expected;
	private final Class<? extends BaseType> received;


	public ArgumentMismatchException(
		String function_name,
		int arg_index,
		Class<? extends BaseType> expected,
		Class<? extends BaseType> received
	){
		super(
			"'%s' expected %s argument to be of type '%s', got '%s'.".formatted(
				function_name,
				nth(arg_index),
				expected.toString(),
				received.toString()
			)
		);
		this.arg_index = arg_index;
		this.expected = expected;
		this.received = received;
	}

	public ArgumentMismatchException(String function_name, ArgumentMismatchException e){
		this(function_name, e.arg_index(), e.expected(), e.received());
	}

	public int arg_index(){ return arg_index; }
	public Class<? extends BaseType> expected(){ return expected; }
	public Class<? extends BaseType> received(){ return received; }

	static private String nth(int index){
		index = index + 1; //0 -> 1st
		return switch(index){
			case 1  -> index + "st";
			case 2  -> index + "nd";
			case 3  -> index + "rd";
			default -> index + "th";
		};
	}
}
