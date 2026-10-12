package exceptions;

import grammar.GrammarRule;
import tokenization.SourceSpan;

public class BraceMismatchException extends SyntaxErrorException{

	final private String expected;
	final private String received;

	public BraceMismatchException(
		String expected, String received, SourceSpan span
	){
		super(make_exception_message(expected, received), span);
		this.received = received;
		this.expected = expected;
	}

	static private String make_exception_message(
		String expected,
		String received
	){
//		final var received_char = received == null ? "" : received.to_char();
		if(expected == null){
			return "This \"%s\" has no matching pair.".formatted(received);
		}

		final var template = "This \"%s\" is not closed properly. "
						   + "Expected \"%s\" but found \"%s\".";

		return template.formatted(
			expected,
			GrammarRule.matching_pair(expected),
			received);
	}

	public String received(){ return received; }
	public String expected(){ return expected; }

}
