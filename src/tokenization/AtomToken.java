package tokenization;

public record AtomToken(
	String str,
	TokenType type,
	SourceSpan span
) implements Token {}
