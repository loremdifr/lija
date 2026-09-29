package types;

import tokenization.Token;

public class LispFalseType extends LispAtomType<Boolean>{

	public LispFalseType(Token token){
		super(token, false);
	}

	@Override
	public String toString(){
		return "false";
	}

}
