package types;

import tokenization.Token;

public class LispNullType extends LispAtomType<Void>{

	public LispNullType(Token token){
		super(token, null);
	}

	@Override
	public String toString(){
		return "null";
	}

}
