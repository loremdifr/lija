package exceptions;

import tokenization.BraceType;
import tokenization.SourceSpan;

public class BraceMismatchException extends SyntaxErrorException{

	public BraceMismatchException(
		BraceType expected, BraceType received, SourceSpan span
	){
		super(make_exception_message(expected, received), span);
	}

	static private String make_exception_message(
		BraceType expected,
		BraceType received
	){
		final var template = "This \"%s\" is not closed properly. "
						   + "Expected \"%s\" but found \"%s\".";
		final var for_brace = switch(expected){
			case PARENS -> '(';
			case SQUARE -> '[';
			case CURLY  -> '{';
		};
		final var wanted = switch(expected){
			case PARENS -> ')';
			case SQUARE -> ']';
			case CURLY  -> '}';
		};
		final var got = switch(received){
			case null   -> '\0';
			case PARENS -> ')';
			case SQUARE -> ']';
			case CURLY  -> '}';
		};
		return template.formatted(for_brace, wanted, got);
	}

}
