package types;

import tokenization.Token;

public class TrueType extends AtomType<Boolean>
implements NumericType{


	public TrueType(Token token){
		super(token, true);
	}

	@Override
	public String toString(){
		return "true";
	}

	@Override
	public Float toFloat(){
		return 1f;
	}

	@Override
	public Integer toInteger(){
		return 1;
	}
}
