package types;

import grammar.SpecialForm;

public class SpecialFormType extends AtomType<SpecialForm>{

	public SpecialFormType(String value_string, SpecialForm special_form){
		super(special_form);
		assert(value_string.equals(special_form.getExpectedToken()));
	}

	@Override
	public String toString(){
		return value().getExpectedToken();
	}
}
