package types;

import tokenization.Token;

abstract public class LispType{
	protected final Token token;

	public LispType(Token token){
		this.token = token;
	}

	public Token token() {
		return token;
	}

}
