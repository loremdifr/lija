package types;

import grammar.ReservedWord;
import tokenization.Token;

public class ReservedWordType extends AtomType<ReservedWord>{

	public ReservedWordType(Token token, ReservedWord keyword){
		super(token, keyword);
		assert(token.str().equals(keyword.getExpectedToken()));
	}

	@Override
	public String toString(){
		return value().getExpectedToken();
	}
}
