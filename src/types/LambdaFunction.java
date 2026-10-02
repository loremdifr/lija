package types;

import tokenization.Token;

public interface LambdaFunction{
	BaseType call(Env env, Token token, BaseType... args);
}
