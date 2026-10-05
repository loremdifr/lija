package exceptions;

import tokenization.SourceSpan;

public class MissingArgumentException extends SyntaxErrorException{

	public MissingArgumentException(
		String function_name,
		int expected_arg_count,
		int received_arg_count,
		SourceSpan span
	){
		super(
			"Too few arguments for '%s'. Expected %d, got %d.".formatted(
				function_name,
				expected_arg_count,
				received_arg_count
			), span
		);
	}
}
