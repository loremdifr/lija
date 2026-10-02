package types;

import tokenization.Token;

public class IntegerType extends AtomType<Integer>
implements NumericType{

	public IntegerType(Token token){
		super(token, Integer.parseInt(token.str()));
	}

	public IntegerType(Token token, int value){
		super(token, value);
	}

	@Override
	public String toString(){
		return "" + this.value();
	}

	@Override
	public Float toFloat(){
		return value.floatValue();
	}

	@Override
	public Integer toInteger(){
		return value;
	}
}
