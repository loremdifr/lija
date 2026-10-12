package types;

import exceptions.BaseException;
import grammar.ReservedWord;
import tokenization.Token;

public class FunctionType extends AtomType<LambdaFunction>{

	public FunctionType(
		Token token,
		LambdaFunction value
	){
		super(token, value);
	}

	public BaseType apply(Env env, Token token, BaseType... args)
	throws BaseException{
		return value.call(env, token, args);
	}

	@Override
	public String toString(){
		return ReservedWord.FUNCTION.toString();
	}
}
