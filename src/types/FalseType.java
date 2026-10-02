package types;

import tokenization.Token;

public class FalseType extends AtomType<Boolean>
implements NumericType{

	public FalseType(Token token){
		super(token, false);
	}

	@Override
	public String toString(){
		return "false";
	}

	@Override
	public Float toFloat(){
		return 0f;
	}

	@Override
	public Integer toInteger(){
		return 0;
	}
}
