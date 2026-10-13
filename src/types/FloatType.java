package types;

import tokenization.Token;

public class FloatType extends AtomType<Float>
implements NumericType{

	public FloatType(String string_value){
		super(Float.parseFloat(string_value));
	}

	public FloatType(
		float value
	){
		super(value);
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
