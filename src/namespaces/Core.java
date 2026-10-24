package namespaces;

import REPL.Env;
import REPL.Evaluator;
import REPL.Parser;
import etc.ContainerType;
import exceptions.ArgumentCountMismatchException;
import exceptions.ReadFileErrorException;
import exceptions.TypeMismatchException;
import grammar.Expr;
import tokenization.Lexer;
import values.*;
import values.Value.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Core extends BaseNamespace{

	public Core(){
		super();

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

	private static Value run(Env valueEnv, Value[] fn_args){
		require_args(1, fn_args.length, "run");
		final var file_content = str_from_file(valueEnv, fn_args);
		//TODO: how do put the file_content inside the actually running program?
		final var parsed_ast = str_parse(valueEnv, new Value[]{file_content});
		return eval(valueEnv, new Value[]{parsed_ast});
	}


	private static Value eval(Env valueEnv, Value[] fn_args){
		require_args(1, fn_args.length, "eval");
		final var first_arg = fn_args[0];
		return Evaluator.evaluate(first_arg, valueEnv);
	}

	private static Value str_parse(Env valueEnv, Value[] fn_args){
		require_args(1, fn_args.length, "str.parse");
		final var first_arg = fn_args[0];
		if(first_arg instanceof StringValue str){
			//unpack string
			final var tokens = new Lexer(str.value(), 0).tokenize();
			final var parsed_ast = Parser.parse_tokens(tokens);
			//TODO: what about the checker? should it check here?

			//it's possible the string is empty or only full of comments:
			return parsed_ast.isEmpty()
				? new NullValue()
				: new ListValue(parsed_ast);

		}
		return first_arg;
	}

	private static Value str_from_file(Env valueEnv, Value[] fn_args){
		require_args(1, fn_args.length, "str.from_file");
		final var first_arg = fn_args[0];
		if(first_arg instanceof StringValue str){
			try{
				final var file_path    = Path.of(str.value());
				final var file_content = Files.readString(file_path);
				return new StringValue(file_content);
			}catch(IOException e){
				throw new ReadFileErrorException(e);
			}
		}
		throw new TypeMismatchException(StringValue.class, first_arg);

	}

	private static Value print_source(Env valueEnv, Value[] fn_args){
		require_args(1, fn_args.length, "print_source");
		System.out.println(Expr.value_to_source(fn_args[0]));
		return new NullValue();
	}

	private static Value to_source_str(Env valueEnv, Value[] fn_args){
		require_args(1, fn_args.length, "to_source_str");
		return new StringValue(
			Expr.value_to_source(fn_args[0])
		);
	}


	private static Value for_loop(Env valueEnv, Value[] fn_args){
		require_args(4, fn_args.length, "for");
		//TODO:
		return new NullValue();
	}

	private static Value while_loop(Env valueEnv, Value[] fn_args){
		require_args(2, fn_args.length, "while");
		//TODO:
		return new NullValue();
	}

	private static Value print(Env valueEnv, Value[] fn_args){
		require_args(1, fn_args.length, "print");
		System.out.print(Expr.value_to_print(fn_args[0]));
		return new NullValue();
	}

	private static Value println(Env valueEnv, Value[] fn_args){
		require_args(1, fn_args.length, "println");
		var out = new StringBuilder();
		for(var arg : fn_args){
			out.append(Expr.value_to_print(arg));
		}
		System.out.println(out);
		return new NullValue();
	}

	private static Value printf(Env valueEnv, Value[] fn_args){
		require_args(2, fn_args.length, "printf");
		//str.fmt "string ${test} interpolation"
		//TODO:
		return new NullValue();
	}

	private static Value list(Env valueEnv, Value[] fn_args){
		return new ListValue(fn_args);
	}

	private static Value is_string(Env valueEnv, Value[] fn_args){
		return is_type(StringValue.class, fn_args);
	}

	private static Value is_list(Env valueEnv, Value[] fn_args){
		return is_type(ListValue.class, fn_args);
	}

	private static BoolValue is_type(Class<?> expected, Value[] fn_args){
		if(fn_args.length == 0)             return new BoolValue(false);
		if(expected.isInstance(fn_args[0])) return new BoolValue(true);
		return new BoolValue(false);
	}

	private static Value is_empty(Env valueEnv, Value[] fn_args){
		if(fn_args.length == 0) return new BoolValue(true);

		return switch(fn_args[0]){
			case ListValue l -> l.isEmpty()
					? new BoolValue(true)
					: new BoolValue(false);

//			case NumericType n -> n.toInteger() == 0
//					? new BoolValue(true)
//					: new BoolValue(false);

			default -> throw new TypeMismatchException(
				ContainerType.class, fn_args[0]
			);
		};
	}

	private static Value count(Env valueEnv, Value[] fn_args){
		if(fn_args.length == 0) return new IntValue(0);
//		if(fn_args[0] instanceof ContainerType c){
//			return new IntValue(c.count());
//		}
		throw new TypeMismatchException(
			ContainerType.class, fn_args[0]
		);
	}

	private static void require_args(
		int expected,
		int received,
		String fn_name
	) throws ArgumentCountMismatchException{
		// TODO: this should be part of how functions are defined
		//       and the way we define core functions should be like user's funcs

		if(received < expected){
			throw new ArgumentCountMismatchException(
				fn_name, expected, received
			);
		}
	}



}
