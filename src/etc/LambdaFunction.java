package etc;

import REPL.ValueEnv;
import exceptions.BaseException;
import values.Value;

public interface LambdaFunction{
	//TODO: should this really throw BaseException or is that a vestige from require_args?
	Value call(
		ValueEnv valueEnv,
		Value... args
	) throws BaseException;
}
