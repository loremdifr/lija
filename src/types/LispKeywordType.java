package types;

import tokenization.Token;

public class LispKeywordType extends LispAtomType<Keyword>{

	public LispKeywordType(Token token, Keyword keyword){
		super(token, keyword);
		assert(token.str().equals(keyword.getExpectedToken()));
	}
}
