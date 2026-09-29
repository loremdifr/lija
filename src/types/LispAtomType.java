package types;

import tokenization.Token;

abstract public class LispAtomType<T> extends LispType{
	protected final T value;

	public LispAtomType(
		Token token,
		T value
	){
		super(token);
		this.value = value;
	}

	public T value(){
		return value;
	}


}
