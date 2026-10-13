package types;

import grammar.Operator;

public class OperatorType extends AtomType<Operator>{

	public OperatorType(String string_value, Operator operator){
		super(operator);
		assert(
			string_value.equals(operator.symbol())
			|| string_value.equals(operator.expands_to())
		);
	}

	@Override
	public String toString(){
		return value().symbol();
	}
}
