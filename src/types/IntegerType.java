package types;

import tokenization.Token;

public class IntegerType extends AtomType<Integer>
implements NumericType{

	public IntegerType(String string_value){
		super(Integer.parseInt(string_value));
	}

	public IntegerType(int value){
		super(value);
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
