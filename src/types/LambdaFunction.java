package types;

public interface LambdaFunction{
	LispType call(LispListType args, Env env);
}
