package namespaces;

import REPL.Evaluator;
import REPL.Reader;
import exceptions.MissingArgumentException;
import exceptions.ReadFileErrorException;
import exceptions.TypeMismatchException;
import grammar.ReservedWord;
import tokenization.Token;
import types.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BiFunction;

public class Core extends BaseNamespace{

	public Core(){
		super();

//		defs.put(Operator.ADD.symbol(),  Core::sum);
//		defs.put("-",  Core::sub);
//		defs.put("*",  Core::mul);
//		defs.put("/",  Core::div);
//
//		defs.put("==", Core::eq);
//		defs.put("!=", Core::neq);
//		defs.put(">",  Core::gt);
//		defs.put(">=", Core::gte);
//		defs.put("<",  Core::lt);
//		defs.put("<=", Core::lte);
//
//		defs.put("&&", Core::and);
//		defs.put("||", Core::or);
//		defs.put("!",  Core::not);

		defs.put("for",      Core::for_loop);
		defs.put("while",    Core::while_loop);

		//lists
		defs.put("list",     Core::list);
		defs.put("is_empty", Core::is_empty);
		defs.put("count",    Core::count);

		//type checking
		defs.put("is_list",  Core::is_list);
		defs.put("is_string", Core::is_string);

		//output
		defs.put("print",    Core::print);
		defs.put("println",  Core::println);
		defs.put("printf",   Core::printf);

		//source, parse, "print readable" stuff
		defs.put("print_source", Core::print_source);
		defs.put("to_source_str", Core::to_source_str);

		defs.put("str.parse", Core::str_parse);

		defs.put("eval", Core::eval);
		defs.put("run", Core::run);

		//strings
		defs.put("str.from_file", Core::str_from_file);
//		defs.put("str.concat", Core::str_concat);
//		defs.put("str.length", Core::str_length);
//		defs.put("str.trim", Core::str_trim);
//		defs.put("str.uppercase", Core::str_uppercase);
//		defs.put("str.lowercase", Core::str_lowercase);
//		defs.put("str.split", Core::str_split);
//		defs.put("str.replace", Core::str_replace);
//		defs.put("str.char_at", Core::str_char_at);
//		defs.put("str.to_int", Core::str_to_int);
//		defs.put("str.to_float", Core::str_to_float);
//		defs.put("str.from_int", Core::str_from_int);
//		defs.put("str.from_float", Core::str_from_float);


		//TODO: assert for testing?

	}


	private static BaseType run(Env env, Token token, BaseType[] fn_args){
		require_args(1, fn_args.length, "run", token);
		final var file_content = str_from_file(env, token, fn_args);
		//TODO: how do put the file_content inside the actually running program?
		final var parsed_ast = str_parse(env, token, new BaseType[]{file_content});
		return eval(env, token, new BaseType[]{parsed_ast});
	}


	private static BaseType eval(Env env, Token token, BaseType[] fn_args){
		require_args(1, fn_args.length, "eval", token);
		final var first_arg = fn_args[0];
		return Evaluator.evaluate(first_arg, env, token);
	}

	private static BaseType str_parse(Env env, Token token, BaseType[] fn_args){
		require_args(1, fn_args.length, "str.parse", token);
		final var first_arg = fn_args[0];
		if(first_arg instanceof StringType str){
			//unpack string
			final var parsed_ast = Reader.parse_string(
				str.value(), 0
			);
			//it's possible the string is empty or only full of comments:
			return parsed_ast.isEmpty()
				? new NullType(token)
				: new ListType(token, parsed_ast);

		}
		return first_arg;
	}

	private static BaseType str_from_file(Env env, Token token, BaseType[] fn_args){
		require_args(1, fn_args.length, "str.from_file", token);
		final var first_arg = fn_args[0];
		if(first_arg instanceof StringType str){
			try{
				final var file_path    = Path.of(str.value());
				final var file_content = Files.readString(file_path);
				return new StringType(token, file_content);
			}catch(IOException e){
				throw new ReadFileErrorException(e, token.span());
			}
		}
		throw new TypeMismatchException(StringType.class, first_arg, token.span());

	}

	private static BaseType print_source(Env env, Token token, BaseType[] fn_args){
		require_args(1, fn_args.length, "print_source", token);
		System.out.println(fn_args[0].toSource());
		return new NullType(token);
	}

	private static BaseType to_source_str(Env env, Token token, BaseType[] fn_args){
		require_args(1, fn_args.length, "to_source_str", token);
		return new StringType(token, fn_args[0].toSource());
	}


	private static BaseType and(Env env, Token token, BaseType[] fn_args){
		require_args(2, fn_args.length, "&&", token);
		for(var arg : fn_args){
			if(!arg.isTruthy()) return new FalseType(token);
		}
		return new TrueType(token);
	}

	private static BaseType or(Env env, Token token, BaseType[] fn_args){
		require_args(2, fn_args.length, "||", token);
		for(var arg : fn_args){
			if(arg.isTruthy()) return new TrueType(token);
		}
		return new FalseType(token);
	}

	private static BaseType not(Env env, Token token, BaseType[] fn_args){
		require_args(1, fn_args.length, "!", token);
		return fn_args[0].isTruthy() ? new FalseType(token) : new TrueType(token);
	}

	private static BaseType for_loop(Env env, Token token, BaseType[] fn_args){
		require_args(4, fn_args.length, "for", token);
		//TODO:
		return new NullType(token);
	}

	private static BaseType while_loop(Env env, Token token, BaseType[] fn_args){
		require_args(2, fn_args.length, "while", token);
		//TODO:
		return new NullType(token);
	}

	public static BaseType sum(Env env, Token token, BaseType[] fn_args){
		return reduce_all(
			"+", token, fn_args, (val, curry) -> curry + val
		);
	}

	private static BaseType sub(Env env, Token token, BaseType[] fn_args){
		return reduce_all(
			"-", token, fn_args, (val, curry) -> curry - val
		);
	}

	private static BaseType mul(Env env, Token token, BaseType[] fn_args){
		return reduce_all(
			"*", token, fn_args, (val, curry) -> curry * val
		);
	}

	private static BaseType div(Env env, Token token, BaseType[] fn_args){
		return reduce_all(
			"/", token, fn_args, (val, curry) -> curry / val
		);
	}

	private static BaseType print(Env env, Token token, BaseType[] fn_args){
		require_args(1, fn_args.length, "print", token);
		System.out.print(fn_args[0].toPrint());
		return new NullType(token);
	}

	private static BaseType println(Env env, Token token, BaseType[] fn_args){
		require_args(1, fn_args.length, "println", token);
		var out = new StringBuilder();
		for(var arg : fn_args){
			out.append(arg.toPrint());
		}
		System.out.println(out);
		return new NullType(token);
	}

	private static BaseType printf(Env env, Token token, BaseType[] fn_args){
		require_args(2, fn_args.length, "printf", token);
		//str.fmt "string ${test} interpolation"
		//TODO:
		return new NullType(token);
	}

	private static BaseType list(Env env, Token token, BaseType[] fn_args){
		return new ListType(token, fn_args);
	}

	private static BaseType is_string(Env env, Token token, BaseType[] fn_args){
		return is_type(StringType.class, token, fn_args);
	}

	private static BaseType is_list(Env env, Token token, BaseType[] fn_args){
		return is_type(ListType.class, token, fn_args);
	}

	private static AtomType<Boolean> is_type(
		Class<?> expected,
		Token token,
		BaseType[] fn_args
	){
		if(fn_args.length == 0)             return new FalseType(token);
		if(expected.isInstance(fn_args[0])) return new TrueType(token);
		return new FalseType(token);
	}

	private static BaseType is_empty(Env env, Token token, BaseType[] fn_args){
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
	}

	private static BaseType count(Env env, Token token, BaseType[] fn_args){
		if(fn_args.length == 0) return new IntegerType(token, 0);
		if(fn_args[0] instanceof ContainerType c){
			return new IntegerType(token, c.count());
		}
		throw new TypeMismatchException(
			ContainerType.class, fn_args[0], token.span()
		);
	}

	private static BaseType eq(Env env, Token token, BaseType[] fn_args){
		return compare_all(
			"==", token, fn_args,
			(a, b) -> a.compareTo(b) == 0
		);
	}

	private static BaseType neq(Env env, Token token, BaseType[] fn_args){
		return compare_all(
			"!=", token, fn_args,
			(a, b) -> a.compareTo(b) != 0
		);
	}

	private static BaseType lt(Env env, Token token, BaseType[] fn_args){
		return compare_all(
			"<", token, fn_args,
			(a, b) -> a.compareTo(b) < 0
		);
	}

	private static BaseType gt(Env env, Token token, BaseType[] fn_args){
		return compare_all(
			">", token, fn_args,
			(a, b) -> a.compareTo(b) > 0
		);
	}

	private static BaseType lte(Env env, Token token, BaseType[] fn_args){
		return compare_all(
			"<=", token, fn_args,
			(a, b) -> a.compareTo(b) <= 0
		);
	}

	private static BaseType gte(Env env, Token token, BaseType[] fn_args){
		return compare_all(
			">=", token, fn_args,
			(a, b) -> a.compareTo(b) >= 0
		);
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
	}
}
