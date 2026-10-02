package types;

import tokenization.Token;

public class FloatType extends AtomType<Float>
implements NumericType{

	public FloatType(Token token){
		super(token, Float.parseFloat(token.str()));
	}

	public FloatType(
		Token token,
		float value
	){
		super(token, value);
	}

	@Override
	public String toString(){
		return "" + this.value();
	}

	@Override
	public Float toFloat(){
		return value();
	}

	@Override
	public Integer toInteger(){
		return value.intValue();
	}
}
