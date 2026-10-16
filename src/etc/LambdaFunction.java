package etc;

import REPL.Env;
import exceptions.BaseException;
import values.Value;

public interface LambdaFunction{
	//TODO: should this really throw BaseException or is that a vestige from require_args?
	Value call(
		Env valueEnv,
		Value... args
	) throws BaseException;
}
