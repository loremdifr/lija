package types;

import tokenization.SourcePos;
import tokenization.Token;
import tokenization.TokenType;

public class LispStringType extends LispAtomType<String>{

	public LispStringType(Token token){
		super(
			token,
			token.str().trim()
				.replaceAll("\\\"", "\"")
				.replaceAll("\\n", "\n")
				.replaceAll("\\\\\\\\", "\\\\")
		);
	}

	@Override
	public String toString(){
		//escape chars
		return this.value
			.replaceAll("\n", "\\n")
			.replaceAll("\"", "\\\"")
			.replaceAll("\\\\", "\\\\\\\\")
			;
	}

	public LispSymbolType toSymbol(){
		final var new_token = token();
		final var stripped_str = token.str().replace("\"", "");
		final var from = new SourcePos(token.from().line(), token.from().column() + 1);
		final var to = new SourcePos(token.to().line(), token.to().column() - 1);
		return new LispSymbolType(new Token(stripped_str, TokenType.SYMBOL, from, to));
	}
}
