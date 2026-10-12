package types;

import grammar.SpecialForm;
import tokenization.Token;

public class SpecialFormType extends AtomType<SpecialForm>{

	public SpecialFormType(Token token, SpecialForm keyword){
		super(token, keyword);
		assert(token.str().equals(keyword.getExpectedToken()));
	}

	@Override
	public String toString(){
		return value().getExpectedToken();
	}
}
