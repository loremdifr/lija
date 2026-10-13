package namespaces;

import REPL.ValueEnv;
import REPL.Evaluator;
import REPL.Reader;
import exceptions.ArgumentCountMismatchException;
import exceptions.ReadFileErrorException;
import exceptions.TypeMismatchException;
import types.*;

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

	private static BaseType run(ValueEnv valueEnv, BaseType[] fn_args){
		require_args(1, fn_args.length, "run");
		final var file_content = str_from_file(valueEnv, fn_args);
		//TODO: how do put the file_content inside the actually running program?
		final var parsed_ast = str_parse(valueEnv, new BaseType[]{file_content});
		return eval(valueEnv, new BaseType[]{parsed_ast});
	}


	private static BaseType eval(ValueEnv valueEnv, BaseType[] fn_args){
		require_args(1, fn_args.length, "eval");
		final var first_arg = fn_args[0];
		return Evaluator.evaluate(first_arg, valueEnv);
	}

	private static BaseType str_parse(ValueEnv valueEnv, BaseType[] fn_args){
		require_args(1, fn_args.length, "str.parse");
		final var first_arg = fn_args[0];
		if(first_arg instanceof StringType str){
			//unpack string
			final var parsed_ast = Reader.parse_string(
				str.value(), 0
			);
			//it's possible the string is empty or only full of comments:
			return parsed_ast.isEmpty()
				? new NullType()
				: new ListType(parsed_ast);

		}
		return first_arg;
	}

	private static BaseType str_from_file(ValueEnv valueEnv, BaseType[] fn_args){
		require_args(1, fn_args.length, "str.from_file");
		final var first_arg = fn_args[0];
		if(first_arg instanceof StringType str){
			try{
				final var file_path    = Path.of(str.value());
				final var file_content = Files.readString(file_path);
				return new StringType(file_content);
			}catch(IOException e){
				throw new ReadFileErrorException(e);
			}
		}
		throw new TypeMismatchException(StringType.class, first_arg);

	}

	private static BaseType print_source(ValueEnv valueEnv, BaseType[] fn_args){
		require_args(1, fn_args.length, "print_source");
		System.out.println(fn_args[0].toSource());
		return new NullType();
	}

	private static BaseType to_source_str(ValueEnv valueEnv, BaseType[] fn_args){
		require_args(1, fn_args.length, "to_source_str");
		return new StringType(fn_args[0].toSource());
	}




	private static BaseType for_loop(ValueEnv valueEnv, BaseType[] fn_args){
		require_args(4, fn_args.length, "for");
		//TODO:
		return new NullType();
	}

	private static BaseType while_loop(ValueEnv valueEnv, BaseType[] fn_args){
		require_args(2, fn_args.length, "while");
		//TODO:
		return new NullType();
	}

	private static BaseType print(ValueEnv valueEnv, BaseType[] fn_args){
		require_args(1, fn_args.length, "print");
		System.out.print(fn_args[0].toPrint());
		return new NullType();
	}

	private static BaseType println(ValueEnv valueEnv, BaseType[] fn_args){
		require_args(1, fn_args.length, "println");
		var out = new StringBuilder();
		for(var arg : fn_args){
			out.append(arg.toPrint());
		}
		System.out.println(out);
		return new NullType();
	}

	private static BaseType printf(ValueEnv valueEnv, BaseType[] fn_args){
		require_args(2, fn_args.length, "printf");
		//str.fmt "string ${test} interpolation"
		//TODO:
		return new NullType();
	}

	private static BaseType list(ValueEnv valueEnv, BaseType[] fn_args){
		return new ListType(fn_args);
	}

	private static BaseType is_string(ValueEnv valueEnv, BaseType[] fn_args){
		return is_type(StringType.class, fn_args);
	}

	private static BaseType is_list(ValueEnv valueEnv, BaseType[] fn_args){
		return is_type(ListType.class, fn_args);
	}

	private static AtomType<Boolean> is_type(Class<?> expected, BaseType[] fn_args){
		if(fn_args.length == 0)             return new FalseType();
		if(expected.isInstance(fn_args[0])) return new TrueType();
		return new FalseType();
	}

	private static BaseType is_empty(ValueEnv valueEnv, BaseType[] fn_args){
		if(fn_args.length == 0) return new TrueType();

		return switch(fn_args[0]){
			case ListType l -> l.isEmpty()
					? new TrueType()
					: new FalseType();

			case NumericType n -> n.toInteger() == 0
					? new TrueType()
					: new FalseType();

			default -> throw new TypeMismatchException(
				ContainerType.class, fn_args[0]
			);
		};
	}

	private static BaseType count(ValueEnv valueEnv, BaseType[] fn_args){
		if(fn_args.length == 0) return new IntegerType(0);
		if(fn_args[0] instanceof ContainerType c){
			return new IntegerType(c.count());
		}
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
