package exceptions;

import tokenization.SourceSpan;

public class ArgumentCountMismatchException extends SyntaxErrorException{

	private final int expected_arg_count;
	private final int received_arg_count;


	public ArgumentCountMismatchException(
		String function_name,
		int expected_arg_count,
		int received_arg_count
	){
		super(
			"'%s' expected %d arguments, got %d.".formatted(
				function_name,
				expected_arg_count,
				received_arg_count
			));
		this.expected_arg_count = expected_arg_count;
		this.received_arg_count = received_arg_count;
	}

	public ArgumentCountMismatchException(
		String function_name,
		ArgumentCountMismatchException e
	){
		this(function_name, e.expected_arg_count(), e.received_arg_count());
	}

	public int expected_arg_count(){ return expected_arg_count; }
	public int received_arg_count(){ return received_arg_count; }
}
