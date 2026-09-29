package types;

import tokenization.Token;

public class LispFunctionType extends LispAtomType<LambdaFunction>{

	public LispFunctionType(
		Token token,
		LambdaFunction value
	){
		super(token, value);
	}

	public LispType apply(LispListType args, Env env){
		return value.call(args, env);
	}

	@Override
	public String toString(){
		return "lambda"; //TODO: not sure about this...
	}
}
