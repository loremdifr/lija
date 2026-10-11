package exceptions;

import tokenization.BraceToken;
import tokenization.SourceSpan;

public class BraceMismatchException extends SyntaxErrorException{

	public BraceMismatchException(
		BraceToken expected, BraceToken received, SourceSpan span
	){
		super(make_exception_message(expected, received), span);
	}

	static private String make_exception_message(
		BraceToken expected,
		BraceToken received
	){
		final var received_char = received == null ? "" : received.to_char();
		if(expected == null){
			return "This \"%s\" has no matching pair.".formatted(received_char);
		}

		final var template = "This \"%s\" is not closed properly. "
						   + "Expected \"%s\" but found \"%s\".";

		return template.formatted(
			expected.to_char(),
			expected.to_matching_char(),
			received_char);
	}

}
