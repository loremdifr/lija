package values;

import REPL.ValueEnv;
import etc.FunctionSignature;
import etc.ID;
import etc.LambdaFunction;
import exceptions.ArgumentCountMismatchException;
import exceptions.ArgumentMismatchException;
import exceptions.BaseException;

import java.util.ArrayList;

public record FunctionValue(
	long id,
	LambdaFunction value,
	FunctionSignature signature
) implements Value{

	public FunctionValue(
		LambdaFunction value,
		FunctionSignature signature
	){
		this(
			ID.next(),
			value,
			signature
		);
	}

	public FunctionValue(
		LambdaFunction value
	){
		this(
			ID.next(),
			value,
			new FunctionSignature(
				new ArrayList<>(),
				NullValue.class,
				NullValue.class
			)
		);
	}

	public FunctionSignature signature(){ return signature; }


	public Value apply(ValueEnv valueEnv, Value... args)
	throws BaseException{
		check_params(args);
		return value.call(valueEnv, args);
	}

	@Override
	public String toString(){
		return signature.toString();
	}

	private void check_params(Value... args)
	throws ArgumentCountMismatchException, ArgumentMismatchException{
		final var params = signature.param_types();
		final var is_variadic = signature.is_variadic();
		final var variadic_type = signature.variadic_type();

		//when it isnt variadic this makes checking much faster
		if(!is_variadic && args.length != params.size()){
			throw new ArgumentCountMismatchException(
				"anonymous function",
				params.size(),
				args.length
			);
		}

		//check that all expected params are there
		for(var i = 0; i < params.size(); i++){
			final var expected = params.get(i).type();
			final var received = args[i].getClass();

			if(!received.equals(expected)){
				throw new ArgumentMismatchException(
					"anonymous function",
					i,
					expected,
					received
				);
			}
		}

		//check the type of the variadics, if it's not any!
		//TODO: we need the actual AnyType here
		if(is_variadic && !variadic_type.equals(Value.class)){
			for(var i = params.size(); i < args.length; i++){
				final var arg_type = args[0].getClass();
				if(!arg_type.equals(variadic_type)){
					throw new ArgumentMismatchException(
						"anonymous function",
						i,
						variadic_type,
						arg_type
					);
				}
			}
		}

	}

}
