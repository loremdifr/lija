package tokenization;

public sealed interface Token permits AtomToken, BraceToken{
	TokenType type();
	String str();
	SourceSpan span();
}
