package types;

import REPL.ValueEnv;
import exceptions.BaseException;

public interface LambdaFunction{
	//TODO: should this really throw BaseException or is that a vestige from require_args?
	BaseType call(
		ValueEnv valueEnv,
		BaseType... args
	) throws BaseException;
}
