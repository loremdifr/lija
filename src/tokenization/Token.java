package tokenization;

public record Token(
	String str,
	TokenType type,
	SourcePos from,
	SourcePos to
){}
