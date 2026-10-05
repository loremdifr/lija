package types;

import tokenization.SourcePos;
import tokenization.Token;
import tokenization.TokenType;

public class StringType extends AtomType<String>
implements ContainerType{

	public StringType(Token token){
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

//	public SymbolType toSymbol(){
//		final var new_token = token();
//		final var stripped_str = token.str().replace("\"", "");
//		final var from = new SourcePos(token.from().line(), token.from().column() + 1);
//		final var to = new SourcePos(token.to().line(), token.to().column() - 1);
//		return new SymbolType(new Token(stripped_str, TokenType.SYMBOL, from, to));
//	}

	@Override
	public boolean isEmpty(){ return toString().isEmpty(); }

	@Override
	public int count(){ return toString().length(); }

}
