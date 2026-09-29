package types;

import tokenization.Token;

public interface LambdaFunction{
	LispType call(Env env, Token token, LispType... args);
}
