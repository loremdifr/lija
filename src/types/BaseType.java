package types;

import tokenization.Token;

abstract public class BaseType{
	protected final Token token;

	public BaseType(Token token){
		this.token = token;
	}

	public Token token() {
		return token;
	}

}
