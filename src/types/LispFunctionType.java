package types;

import tokenization.Token;

public class LispFunctionType extends LispAtomType<LambdaFunction>{

	public LispFunctionType(
		Token token,
		LambdaFunction value
	){
		super(token, value);
	}

	public LispType apply(Env env, Token token, LispType... args){
		return value.call(env, token, args);
	}

	@Override
	public String toString(){
		return "lambda"; //TODO: not sure about this...
	}
}
