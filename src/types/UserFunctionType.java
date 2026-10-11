package types;

import tokenization.Token;

public class UserFunctionType extends AtomType<ListType>{

	private ListType params;
	private Env env;

	public UserFunctionType(
		Token token,
		ListType fn_body,
		ListType params,
		Env env
	){
		super(token, fn_body);
		this.params = params;
		this.env = env;
	}

	public ListType fn_body(){
		return this.value;
	}
	public ListType params(){
		return this.params;
	}
	public Env env(){
		return this.env;
	}

	@Override
	public String toString(){
		return ReservedWord.FUNCTION.toString();
	}

}
