package types;

import tokenization.Token;

import java.util.Objects;

public class LispSymbolType extends LispAtomType<String>{

	public LispSymbolType(Token token){
		super(token, token.str());
	}

	@Override
	public String toString(){
		return value;
	}

	@Override
	public boolean equals(Object o){
		if(o instanceof LispSymbolType s){
			return s.value.equals(value);
		}
		return false;
	}

	@Override
	public int hashCode(){
		return Objects.hash(value);
	}
}
