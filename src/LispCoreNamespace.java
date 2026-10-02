import exceptions.SyntaxErrorException;
import exceptions.TypeMismatchException;
import types.*;

public class LispCoreNamespace extends LispNamespace{

	public LispCoreNamespace(){
		super();

		//addition
		this.defs.put("+", (_, token, fn_args) -> {
			if(fn_args.length == 0) return new IntegerType(token,0);
			var result = 0.0f;
			for(int i = 0; i < fn_args.length; i++){
				final var val = lisp_type_to_float(fn_args[i]);
				if(i == 0){
					result = val;
				}else{
					result += val;
				}
			}
			return result == (int)result
				? new IntegerType(token, (int)result)
				: new FloatType(token, result);
		});


		//substraction
		this.defs.put("-", (_, token, fn_args) -> {
			if(fn_args.length == 0) return new IntegerType(token,0);
			var result = 0.0f;
			for(int i = 0; i < fn_args.length; i++){
				final var val = lisp_type_to_float(fn_args[i]);
				if(i == 0){
					result = val;
				}else{
					result -= val;
				}
			}
			return result == (int)result
				? new IntegerType(token, (int)result)
				: new FloatType(token, result);
		});

		//mult
		this.defs.put("*", (_, token, fn_args) -> {
			if(fn_args.length == 0) return new IntegerType(token,0);
			var result = 0.0f;
			for(int i = 0; i < fn_args.length; i++){
				final var val = lisp_type_to_float(fn_args[i]);
				if(i == 0){
					result = val;
				}else{
					result *= val;
				}
			}
			return result == (int)result
				? new IntegerType(token, (int)result)
				: new FloatType(token, result);
		});

		//div
		this.defs.put("/", (_, token, fn_args) -> {
			if(fn_args.length == 0) return new IntegerType(token,0);
			var result = 0.0f;
			for(int i = 0; i < fn_args.length; i++){
				final var val = lisp_type_to_float(fn_args[i]);
				if(i == 0){
					result = val;
				}else{
					result /= val;
				}
			}
			return result == (int)result
				? new IntegerType(token, (int)result)
				: new FloatType(token, result);
		});

		//print
		//TODO: can be not an atom type that why it fails here
//		this.defs.put("print", (_, token, fn_args) -> {
//			if(fn_args.length > 0){
//				System.out.print(fn_args[0].);
//			}
//			return new LispNullType(token);
//		});

		//TODO: list -- takes all params and returns them as a list
		//TODO: is_list
		//TODO: is_empty
		//TODO: count
		//TODO: == != < > <= >=

	}


	private static float lisp_type_to_float(BaseType lisp_type)
	throws TypeMismatchException{
		return switch(lisp_type){
			case NumericType n -> n.toFloat();
			case ContainerType e when e.isEmpty() -> 0.0f;
			default -> throw new TypeMismatchException(
				NumericType.class,
				lisp_type,
				lisp_type.token().from(),
				lisp_type.token().to()
			);
		};
	};
}
