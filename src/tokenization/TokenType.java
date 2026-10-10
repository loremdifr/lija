package tokenization;

public enum TokenType{
	WHITESPACE,
	SYMBOL,
	CHAR,
	STRING,
	COMMENT,

	//TODO: this could probably be different
	OPEN_PARENS,
	CLOSE_PARENS,
	OPEN_BRACKETS,
	CLOSE_BRACKETS,
	OPEN_CURLY,
	CLOSE_CURLY,
}
