package values;

import etc.ID;
import grammar.SpecialForm;

//TODO: separate forms from types
public record SpecialFormValue(
	long id,
	SpecialForm value
) implements Value{

	public SpecialFormValue(String value_string, SpecialForm value){
		this(ID.next(), value);
		assert(value_string.equals(value.getExpectedToken()));
	}

	@Override
	public String toString(){
		return value().getExpectedToken();
	}
}
