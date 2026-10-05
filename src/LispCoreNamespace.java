import exceptions.MissingArgumentException;
import exceptions.MissingCloseParensException;
import exceptions.SyntaxErrorException;
import exceptions.TypeMismatchException;
import tokenization.Token;
import types.*;

import java.util.function.BiFunction;

public class LispCoreNamespace extends LispNamespace{

	public LispCoreNamespace(){
		super();

		this.defs.put("+", (_, token, fn_args) -> reduce_all(
			"+", token, fn_args, (val, curry) -> curry + val
		));

		this.defs.put("-", (_, token, fn_args) -> reduce_all(
			"-", token, fn_args, (val, curry) -> curry - val
		));

		this.defs.put("*", (_, token, fn_args) -> reduce_all(
			"*", token, fn_args, (val, curry) -> curry * val
		));

		this.defs.put("/", (_, token, fn_args) -> reduce_all(
			"/", token, fn_args, (val, curry) -> curry / val
		));

		//print
		this.defs.put("print", (_, token, fn_args) -> {
			require_args(1, fn_args.length, "print", token);
			System.out.print(fn_args[0].toString());
			return new NullType(token);
		});

		//println
		this.defs.put("println", (_, token, fn_args) -> {
			require_args(1, fn_args.length, "println", token);
			System.out.println(fn_args[0].toString());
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
					ContainerType.class, fn_args[0], token.span()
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
				ContainerType.class, fn_args[0], token.span()
			);
		});

		this.defs.put("==", (_, token, fn_args) -> compare_all(
			"==", token, fn_args,
			(a, b) -> a.compareTo(b) == 0
		));

		this.defs.put("!=", (_, token, fn_args) -> compare_all(
			"!=", token, fn_args,
			(a, b) -> a.compareTo(b) != 0
		));

		this.defs.put("<", (_, token, fn_args) -> compare_all(
			"<", token, fn_args,
			(a, b) -> a.compareTo(b) < 0
		));

		this.defs.put(">", (_, token, fn_args) -> compare_all(
			">", token, fn_args,
			(a, b) -> a.compareTo(b) > 0
		));

		this.defs.put("<=", (_, token, fn_args) -> compare_all(
			"<=", token, fn_args,
			(a, b) -> a.compareTo(b) <= 0
		));

		this.defs.put(">=", (_, token, fn_args) -> compare_all(
			">=", token, fn_args,
			(a, b) -> a.compareTo(b) >= 0
		));

	}


	private static BaseType reduce_all(
		String fn_name,
		Token token,
		BaseType[] fn_args,
		BiFunction<Float, Float, Float> reducer
	) throws MissingArgumentException, TypeMismatchException{
		//TODO: in lisp, (- 4) => -4 , (- 4 1) => 3
		require_args(1, fn_args.length, fn_name, token);
		Float result = 0.0f;
		for(int i = 0; i < fn_args.length; i++){
			final var val = lisp_type_to_float(fn_args[i]);
			if(i == 0){
				result = val;
			}else{
				result = reducer.apply(val, result);
			}
		}
		return result.intValue() == result
			? new IntegerType(token, result.intValue())
			: new FloatType(token, result);
	}

	private static AtomType<Boolean> compare_all(
		String fn_name,
		Token token,
		BaseType[] fn_args,
		BiFunction<NumericType, NumericType, Boolean> comparator
	) throws MissingArgumentException {
		require_args(2, fn_args.length, fn_name, token);
		for(int i = 1; i < fn_args.length; i++){
			if(fn_args[i - 1] instanceof NumericType a
			&& fn_args[i] instanceof NumericType b){
				if(!comparator.apply(a, b)) return new FalseType(token);
			}
		}
		return new TrueType(token);
	}


	private static void require_args(
		int expected,
		int received,
		String fn_name,
		Token token
	) throws MissingArgumentException{
		// TODO: this should be part of how functions are defined
		//       and the way we define core functions should be like user's funcs

		// TODO: when we throw this it seems to use the wrong token:
		//       for example this line of code:
		//       (var test 123) (!= test)
		//	     throws like this:
		// MissingArgument @ 0:0: Too few arguments for '!='. Expected 2, got 1.
		// (var test 123) (!= test)
		// ^
		//       which makes no sense. It should throw at the '!=' location.
		if(received < expected){
			throw new MissingArgumentException(
				fn_name, expected, received, token.span()
			);
		}
	}


	private static float lisp_type_to_float(BaseType lisp_type)
	throws TypeMismatchException{
		return switch(lisp_type){
			case NumericType n -> n.toFloat();
			case ContainerType e when e.isEmpty() -> 0.0f;
			default -> throw new TypeMismatchException(
				NumericType.class,
				lisp_type,
				lisp_type.token().span()
			);
		};
	};
}
