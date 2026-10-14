package types;

import REPL.ValueEnv;
import exceptions.ArgumentCountMismatchException;
import exceptions.ArgumentMismatchException;
import exceptions.BaseException;

import java.util.ArrayList;

public class FunctionType extends AtomType<LambdaFunction>{

	private final FunctionSignature signature;

	public FunctionType(
		LambdaFunction value,
		FunctionSignature signature
	){
		super(value);
		this.signature = signature;
	}

	public FunctionType(LambdaFunction value){
		this(
			value,
			new FunctionSignature(
				new ArrayList<>(),
				NullType.class,
				NullType.class
			)
		);
	}

	public FunctionSignature signature(){ return signature; }


	public BaseType apply(ValueEnv valueEnv, BaseType... args)
	throws BaseException{
		check_params(args);
		return value.call(valueEnv, args);
	}

	@Override
	public String toString(){
		return signature.toString();
	}

	private void check_params(BaseType... args)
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
		if(is_variadic && !variadic_type.equals(BaseType.class)){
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
