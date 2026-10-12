package types;

import grammar.ReservedWord;
import tokenization.Token;
//NOTE: this shouldn't be needed, no?

public class UserFunctionType extends AtomType<ListType>{

	private final ListType params;
	private final Env env;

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
