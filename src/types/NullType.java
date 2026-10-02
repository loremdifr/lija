package types;

import tokenization.Token;

public class NullType extends AtomType<Void>
implements NumericType{


	public NullType(Token token){
		super(token, null);
	}

	@Override
	public String toString(){
		return "null";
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
