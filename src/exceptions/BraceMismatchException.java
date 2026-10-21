package exceptions;

import grammar.LexicalRule;
import grammar.SyntacticRule;
import tokenization.TokenType;

public class BraceMismatchException extends SyntaxErrorException{

	final private TokenType expected;
	final private TokenType received;

	public BraceMismatchException(
		TokenType expected, TokenType received
	){
		super(make_exception_message(expected, received));
		this.received = received;
		this.expected = expected;
	}

	static private String make_exception_message(
		TokenType expected,
		TokenType received
	){
		if(expected == null){
			return "This \"%s\" has no matching pair.".formatted(
				LexicalRule.token_type_to_string(received)
			);
		}

		final var matching = SyntacticRule.matching_pair(expected);
		final var matching_str = LexicalRule.token_type_to_string(matching);
		final var received_str = LexicalRule.token_type_to_string(received);
		final var expected_str = LexicalRule.token_type_to_string(expected);

		final var template = "This \"%s\" is not closed properly. "
						   + "Expected \"%s\" but found \"%s\".";

		return template.formatted(expected_str, matching_str, received_str);
	}

	public TokenType received(){ return received; }
	public TokenType expected(){ return expected; }

}
