package values;

import REPL.Env;
import etc.ID;
//NOTE: maybe i can simply tag the FunctionType..?

public record UserFunctionValue(
	long id,
	ListValue fn_body,
	ListValue params,
	Env env
) implements Value{

	public UserFunctionValue(
		ListValue fn_body,
		ListValue params,
		Env env
	){
		this(ID.next(), fn_body, params, env);
	}

}
