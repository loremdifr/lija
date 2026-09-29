package types;

import tokenization.Token;

public class LispReservedWordType extends LispAtomType<Keyword>{

	public LispReservedWordType(Token token, Keyword keyword){
		super(token, keyword);
		assert(token.str().equals(keyword.getExpectedToken()));
	}
}
