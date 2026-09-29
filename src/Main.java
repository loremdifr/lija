import exceptions.InvalidSymbolException;
import exceptions.MissingCloseParensException;
import exceptions.SyntaxErrorException;
import types.*;

import java.util.ArrayList;
import java.util.Scanner;

public class Main{

	public static void main(String[] args){
		var scanner = new Scanner(System.in);
		var rep_env = init_env();

		while(true){
			System.out.print("$repl> ");
			String in = scanner.nextLine();
			if(in.startsWith("exit")) return;
			var out = read_eval_print(in, rep_env);
			System.out.println(out);

		}
	}

	public static String read_eval_print(String in, Env repl_env){
		try{
			var ast = new Reader().readString(in);
			var evaluated_ast = ast.stream().map(
				lisp_type -> new Evaluator()
					.evaluate(lisp_type, repl_env)
			).toList();
			return new Printer().printString(
				new ArrayList<>(evaluated_ast)
			);
		}catch(SyntaxErrorException e){
			// ExceptionFormatter() ?
			System.err.println("error @ %d:%d: %s".formatted(
				e.getFrom().line(),
				e.getFrom().column(),
				e.getMessage()
			));
			//TODO: print the actual line here instead of the full input
			System.err.println(in);
			final var cols_before = e.getFrom().column();
			final var cols_after  = e.getTo().column() - cols_before;
			var annotation = new StringBuilder("");
			annotation.append(" ".repeat(cols_before));
			annotation.append("^");
			annotation.append("~".repeat(cols_after));
			System.err.println(annotation.toString());
			return "";
		}
	}

	public static Env init_env(){
		var initial_env = new Env(null);
		//TODO: perhaps static?
		initial_env.defineCoreFunction("+", (fn_args, _) -> {
			final var a = fn_args.popFront();
			final var b = fn_args.popFront();
			if(a instanceof LispIntegerType a_int
			&& b instanceof LispIntegerType b_int){
				//TODO: merge tokens somehow
				return new LispIntegerType(
					a.token(),
					a_int.value() + b_int.value()
				);
			}
			if(a instanceof LispFloatType a_float
			&& b instanceof LispFloatType b_float){
				return new LispFloatType(
					a.token(),
					a_float.value() + b_float.value()
				);
			}
			//TODO: we need to allow for implicit conversion
			//      for example int and float params should result in float
			throw new IllegalArgumentException("operands not compatible");
		});

		initial_env.defineCoreFunction("-", (fn_args, _) -> {
			final var a = fn_args.popFront();
			final var b = fn_args.popFront();
			if(a instanceof LispIntegerType a_int
			&& b instanceof LispIntegerType b_int){
				return new LispIntegerType(
					a.token(),
					a_int.value() - b_int.value());
			}
			if(a instanceof LispFloatType a_float
			&& b instanceof LispFloatType b_float){
				return new LispFloatType(
					a.token(),
					a_float.value() - b_float.value());
			}
			throw new IllegalArgumentException("operands not compatible");
		});

		initial_env.defineCoreFunction("*", (fn_args, _) -> {
			final var a = fn_args.popFront();
			final var b = fn_args.popFront();
			if(a instanceof LispIntegerType a_int
			&& b instanceof LispIntegerType b_int){
				return new LispIntegerType(
					a.token(),
					a_int.value() * b_int.value());
			}
			if(a instanceof LispFloatType a_float
			&& b instanceof LispFloatType b_float){
				return new LispFloatType(
					a.token(),
					a_float.value() * b_float.value());
			}
			throw new IllegalArgumentException("operands not compatible");
		});

		initial_env.defineCoreFunction("/", (fn_args, _) -> {
			final var a = fn_args.popFront();
			final var b = fn_args.popFront();
			if(a instanceof LispIntegerType a_int
			&& b instanceof LispIntegerType b_int){
				return new LispIntegerType(
					a.token(),
					a_int.value() / b_int.value());
			}
			if(a instanceof LispFloatType a_float
			&& b instanceof LispFloatType b_float){
				return new LispFloatType(
					a.token(),
					a_float.value() / b_float.value());
			}
			throw new IllegalArgumentException("operands not compatible");
		});

		return initial_env;
	}

}