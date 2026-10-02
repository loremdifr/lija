package types;

import tokenization.Token;

abstract public class AtomType<T> extends BaseType{
	protected final T value;

	public AtomType(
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
