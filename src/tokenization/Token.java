package tokenization;

public record Token(
	String str,
	TokenType type,
	SourceSpan span
){}
