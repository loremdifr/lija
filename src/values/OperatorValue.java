package values;

import etc.ID;
import grammar.Operator;

//TODO: should this just be a symbol?
public record OperatorValue(
	long id,
	Operator value
) implements Value{

	public OperatorValue(String string_value, Operator operator){
		this(ID.next(), operator);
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
