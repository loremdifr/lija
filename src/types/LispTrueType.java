package types;

import tokenization.Token;

public class LispTrueType extends LispAtomType<Boolean>{

	public LispTrueType(Token token){
		super(token, true);
	}

	@Override
	public String toString(){
		return "true";
	}

}
