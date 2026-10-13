package types;

import REPL.ValueEnv;
import exceptions.ArgumentCountMismatchException;
import exceptions.ArgumentMismatchException;
import exceptions.BaseException;
import grammar.SpecialForm;
import tokenization.Token;

import java.util.ArrayList;
import java.util.List;

public class FunctionType extends AtomType<LambdaFunction>{

	//TODO: move this out

	//TODO: support variadics?
	private final List<FunctionParam> params;

//	private final Map<String, BaseType> param;

	public FunctionType(
		LambdaFunction value,
		List<FunctionParam> params
	){
		super(value);
		this.params = params;
	}

	public FunctionType(
		LambdaFunction value
	){
		this(value, new ArrayList<>());
	}


	public BaseType apply(ValueEnv valueEnv, BaseType... args)
	throws BaseException{
		check_params(args);
		return value.call(valueEnv, args);
	}

	@Override
	public String toString(){
		return SpecialForm.FUNCTION.toString();
	}

	private void check_params(BaseType... args)
	throws ArgumentCountMismatchException, ArgumentMismatchException{
		if(args.length != params.size()){
			throw new ArgumentCountMismatchException(
				"anonymous function",
				params.size(),
				args.length
			);
		}

		for(var i = 0; i < args.length; i++){
			@SuppressWarnings("unchecked")
			final var received = (Class<BaseType>) args[i].getClass();
			final var expected = params.get(i).type();
			if(!received.equals(expected)){
				throw new ArgumentMismatchException(
					"anonymous function",
					i,
					expected,
					received
				);
			}
		}
	}

}

