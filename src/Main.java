import exceptions.InvalidSymbolException;
import exceptions.MissingCloseParensException;
import exceptions.SyntaxErrorException;
import types.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import java.util.function.Consumer;
import java.util.function.Function;

public class Main{

	public static void main(String[] args){
		var scanner = new Scanner(System.in);
		var rep_env = init_env();

		while(true){
			System.out.print("$repl> ");
			String in = scanner.nextLine();
			if(in.startsWith("exit")) return;
			read_eval_print(in, rep_env);
		}
	}

	public static void read_eval_print(String in, Env repl_env){
		try{
			var ast = new Reader().readString(in);
			var evaluated_ast = ast.stream().map(
				lisp_type -> new Evaluator()
					.evaluate(lisp_type, repl_env)
			).toList();
			final var out = new Printer().printString(
				new ArrayList<>(evaluated_ast)
			);
			System.out.println(out);
		}catch(SyntaxErrorException e){
			// TODO: do we want a class like ExceptionFormatter  to handle this..?
			// TODO: we should make sure we print the surrounding context
			final var lines = Arrays.stream(in.split("\n")).toList();
			final var line  = lines.get(e.getFrom().line() - 1);

			//error highlight
			final var in_same_line = e.getTo().column() == e.getFrom().column();
			final var cols_before  = e.getFrom().column();
			final var cols_after   = in_same_line
				? e.getTo().column() - cols_before
				: line.length() - cols_before;

			System.err.printf(
				"error @ %d:%d: %s\n",
				e.getFrom().line(),
				e.getFrom().column(),
				e.getMessage()
			);

			System.err.println(line);
			System.err.printf(
				"%s^%s\n",
				" ".repeat(cols_before),
				"~".repeat(cols_after - 1)
			);
			System.out.println(); //TODO: it gets stuck without this, why.?
		}
	}

	public static Env init_env(){
		var initial_env = new Env(null);

		//core functions
		//TODO: we probably want to move this to a separate file
		//TODO: a lot of repeated code here..

		//addition
		initial_env.defineCoreFunction("+", (_, token, fn_args) -> {
			if(fn_args.length == 0) return new LispIntegerType(token,0);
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
				? new LispIntegerType(token, (int)result)
				: new LispFloatType(token, result);
		});

		//substraction
		initial_env.defineCoreFunction("-", (_, token, fn_args) -> {
			if(fn_args.length == 0) return new LispIntegerType(token,0);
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
				? new LispIntegerType(token, (int)result)
				: new LispFloatType(token, result);
		});

		//mult
		initial_env.defineCoreFunction("*", (_, token, fn_args) -> {
			if(fn_args.length == 0) return new LispIntegerType(token,0);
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
				? new LispIntegerType(token, (int)result)
				: new LispFloatType(token, result);
		});

		//div
		initial_env.defineCoreFunction("/", (_, token, fn_args) -> {
			if(fn_args.length == 0) return new LispIntegerType(token,0);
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
				? new LispIntegerType(token, (int)result)
				: new LispFloatType(token, result);
		});

		return initial_env;
	}

	public static float lisp_type_to_float(LispType lisp_type) {
		return switch(lisp_type){
			case LispIntegerType lit -> (float)lit.value();
			case LispFloatType lft   -> lft.value();
			case LispTrueType _      -> 1.0f;
			default -> 0.0f;
		};
	};

}