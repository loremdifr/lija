package types;

import tokenization.Token;

public class LispIntegerType extends LispAtomType<Integer>{

	public LispIntegerType(Token token){
		super(token, Integer.parseInt(token.str()));
	}

	public LispIntegerType(Token token, int value){
		super(token, value);
	}

	@Override
	public String toString(){
		return "" + this.value();
	}
}
