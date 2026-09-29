package types;

import tokenization.Token;

public class LispFloatType extends LispAtomType<Float>{

	public LispFloatType(Token token){
		super(token, Float.parseFloat(token.str()));
	}

	public LispFloatType(
		Token token,
		float value
	){
		super(token, value);
	}

	@Override
	public String toString(){
		return "" + this.value();
	}
}
