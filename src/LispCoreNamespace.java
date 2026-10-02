import exceptions.MissingArgumentException;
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
		this.defs.put("print", (_, token, fn_args) -> {
			if(fn_args.length > 0){
				System.out.print(fn_args[0].toString());
			}
			return new NullType(token);
		});

		//println
		this.defs.put("println", (_, token, fn_args) -> {
			if(fn_args.length > 0){
				System.out.println(fn_args[0].toString());
			}
			return new NullType(token);
		});

		//list
		this.defs.put("list", (_, token, fn_args) -> {
			return new ListType(token, fn_args);
		});

		//is_list
		this.defs.put("is_list", (_, token, fn_args) -> {
			if(fn_args.length == 0) return new FalseType(token);
			if(fn_args[0] instanceof ListType) return new TrueType(token);
			return new FalseType(token);
		});

		//is_empty
		this.defs.put("is_empty", (_, token, fn_args) -> {
			if(fn_args.length == 0) return new TrueType(token);
			return switch(fn_args[0]){
				case ListType l -> l.isEmpty()
						? new TrueType(token)
						: new FalseType(token);
				case NumericType n -> n.toInteger() == 0
						? new TrueType(token)
						: new FalseType(token);
				default -> throw new TypeMismatchException(
					ContainerType.class, fn_args[0], token.from(), token.to()
				);
			};
		});

		//count
		this.defs.put("count", (_, token, fn_args) -> {
			if(fn_args.length == 0) return new IntegerType(token, 0);
			if(fn_args[0] instanceof ContainerType c){
				return new IntegerType(token, c.count());
			}
			throw new TypeMismatchException(
				ContainerType.class, fn_args[0], token.from(), token.to()
			);
		});

		// ==
		this.defs.put("==", (_, token, fn_args) -> {
			if(fn_args.length < 2){
				throw new MissingArgumentException(
					"==", 2, fn_args.length,
					token.from(),
					token.to()
				);
			}
			for(int i = 1; i < fn_args.length; i++){
				if(!fn_args[0].equals(fn_args[1])){
					return new FalseType(token);
				}
			}
			return new TrueType(token);
		});
		// !=
//		this.defs.put("!=", (_, token, fn_args) -> {
//		});
		// <
		// >
		// <=
		// >=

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
