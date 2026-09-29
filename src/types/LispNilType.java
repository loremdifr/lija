package types;

import tokenization.Token;

public class LispNilType extends LispAtomType<Void>{

	public LispNilType(Token token){
		super(token, null);
	}

	@Override
	public String toString(){
		return "nil";
	}

}
