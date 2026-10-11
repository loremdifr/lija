package tokenization;

public record BraceToken(
	String str,
	TokenType type,
	SourceSpan span,
	BraceType brace_type,
	BraceDir brace_direction
) implements Token {
	public BraceToken{
		if(type != TokenType.BRACE){
			throw new IllegalArgumentException(
				"token must be of type BRACE for a BraceToken"
			);
		}
	}

	public char to_char(){
		return char_of(brace_type(), brace_direction());
	}

	public char to_matching_char(){
		return char_of(brace_type(),
			brace_direction() == BraceDir.CLOSE
				? BraceDir.OPEN
				: BraceDir.CLOSE
		);
	}

	static private char char_of(BraceType brace_type, BraceDir brace_direction){
		return switch(brace_direction){
			case OPEN -> switch(brace_type){
				case PARENS -> '(';
				case SQUARE -> '[';
				case CURLY -> '{';
			};
			case CLOSE -> switch(brace_type){
				case PARENS -> ')';
				case SQUARE -> ']';
				case CURLY -> '}';
			};
		};
	}
}
