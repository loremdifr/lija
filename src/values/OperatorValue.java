package values;

import etc.ID;
import grammar.Operator;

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

}
