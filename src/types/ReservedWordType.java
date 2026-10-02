package types;

import tokenization.Token;

public class ReservedWordType extends AtomType<ReservedWord>{

	public ReservedWordType(Token token, ReservedWord keyword){
		super(token, keyword);
		assert(token.str().equals(keyword.getExpectedToken()));
	}
}
