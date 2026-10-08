package types;

import tokenization.Token;

abstract public class BaseType{
	protected final Token token;

	public BaseType(Token token){
		this.token = token;
	}

	public Token token() {
		return token;
	}

	public boolean isTruthy(){
		return switch(this){
			case FalseType _   -> false;
			case NullType _    -> false;
			case ListType l    -> !l.isEmpty();
			case IntegerType i -> i.value() != 0;
			case FloatType f   -> f.value() != 0.0;
			case StringType s  -> !s.value().isEmpty();
			default            -> true;
		};
	}

	public String toSource(){
		return this.toString();
	}

	public String toPrint(){
		return this.toString();
	}

}
