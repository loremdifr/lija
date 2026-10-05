package types;

import exceptions.BaseException;
import tokenization.Token;

public interface LambdaFunction{
	BaseType call(
		Env env,
		Token token,
		BaseType... args
	) throws BaseException;
}
