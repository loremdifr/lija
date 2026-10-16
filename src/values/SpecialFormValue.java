package values;

import etc.ID;
import grammar.SpecialForm;

public record SpecialFormValue(
	long id,
	SpecialForm value
) implements Value{

	public SpecialFormValue(String value_string, SpecialForm value){
		this(ID.next(), value);
		assert(value_string.equals(value.getExpectedToken()));
	}

}
