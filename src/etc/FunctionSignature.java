package etc;

import values.Value;

import java.util.List;

public record FunctionSignature(
	List<FunctionParam> param_types,
	Class<? extends Value> return_type,
	Class<? extends Value> variadic_type
){

	public boolean is_variadic(){
		return (variadic_type != null);
	}

	@Override
	public String toString(){
		final var formatted_params = "x:int"; //TODO:
		final var return_type = "void"; //TODO:
		return "(%s):%s".formatted(
			formatted_params,
			return_type
		);
	}

}
