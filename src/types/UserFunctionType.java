package types;

import REPL.ValueEnv;
import grammar.SpecialForm;
//NOTE: maybe i can simply tag the FunctionType..?

public class UserFunctionType extends AtomType<ListType>{

	private final ListType params;
	private final ValueEnv valueEnv;

	public UserFunctionType(
		ListType fn_body,
		ListType params,
		ValueEnv valueEnv
	){
		super(fn_body);
		this.params = params;
		this.valueEnv = valueEnv;
	}

	public ListType fn_body(){
		return this.value;
	}

	public ListType params(){
		return this.params;
	}

	public ValueEnv env(){
		return this.valueEnv;
	}

	@Override
	public String toString(){
		return SpecialForm.FUNCTION.toString();
	}

}
