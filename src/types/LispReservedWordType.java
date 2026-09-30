package types;

import tokenization.Token;

public class LispReservedWordType extends LispAtomType<ReservedWord>{

	public LispReservedWordType(Token token, ReservedWord keyword){
		super(token, keyword);
		assert(token.str().equals(keyword.getExpectedToken()));
	}
}
