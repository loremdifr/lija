package types;

import grammar.Operator;
import tokenization.Token;

public class OperatorType extends AtomType<Operator>{

	public OperatorType(Token token, Operator keyword){
		super(token, keyword);
		assert(
			token.str().equals(keyword.symbol())
			|| token.str().equals(keyword.expands_to())
		);
	}

	@Override
	public String toString(){
		return value().symbol();
	}
}
