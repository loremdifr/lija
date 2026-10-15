package values;

import REPL.ValueEnv;
import etc.ID;
import grammar.SpecialForm;
//NOTE: maybe i can simply tag the FunctionType..?

public record UserFunctionValue(
	long id,
	ListValue fn_body,
	ListValue params,
	ValueEnv value_env
) implements Value{

	public UserFunctionValue(
		ListValue fn_body,
		ListValue params,
		ValueEnv value_env
	){
		this(ID.next(), fn_body, params, value_env);
	}

	@Override
	public String toString(){
		return SpecialForm.FUNCTION.toString();
	}

}
