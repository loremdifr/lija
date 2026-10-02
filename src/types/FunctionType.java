package types;

import tokenization.Token;

public class FunctionType extends AtomType<LambdaFunction>{

	public FunctionType(
		Token token,
		LambdaFunction value
	){
		super(token, value);
	}

	public BaseType apply(Env env, Token token, BaseType... args){
		return value.call(env, token, args);
	}

	@Override
	public String toString(){
		return ReservedWord.FUNC.toString();
	}
}
