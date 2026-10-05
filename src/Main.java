import exceptions.BaseException;
import exceptions.MissingArgumentException;
import tokenization.Token;
import types.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class Main{

	public static Evaluator evaluator;

	public static void main(String[] args){
		evaluator = new Evaluator();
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
				lisp_type -> evaluator.evaluate(
					lisp_type, repl_env, ast.getFirst().token()
			)).toList();
			final var out = new Printer().printString(
				new ArrayList<>(evaluated_ast)
			);
			System.out.println(out);
		}catch(BaseException e){
			print_exception(e, in);
		}
	}

	public static void print_exception(BaseException e, String in){
		// TODO: do we want a class like ExceptionFormatter  to handle this..?
		// TODO: we should make sure we print the surrounding context
		final var lines = Arrays.stream(in.split("\n")).toList();
		final var line  = lines.get(Math.max(0, e.span().from().line() - 1));

		//error highlight
		final var from = e.span().from();
		final var to   = e.span().to();
		final var in_same_line = to.line() == from.line();
		final var cols_before  = from.column();
		final var cols_after   = in_same_line
			? to.column() - cols_before
			: line.length() - cols_before;

		System.err.printf(
			"error [%s] @ %d:%d: %s\n",
			e.toString(),
			from.line(),
			from.column(),
			e.getMessage()
		);

		// NOTE: we replace tabs to print more nicely, and ensure that the
		//       pointer to error aligns properly
		System.err.println(line.replace("\t", " "));
		System.err.printf(
			"%s^%s\n",
			" ".repeat(cols_before),
			"~".repeat(Math.max(0, cols_after - 1))
		);
		System.err.flush();

		//stack trace
		System.err.println("stack trace:");
		for(var stack_frame : evaluator.stack_trace()){
			System.err.printf(
				"⤷%s (%d:%d)\n",
				stack_frame.str(),
				stack_frame.span().from().line(),
				stack_frame.span().from().column()
			);
		}
		System.err.flush();

	}

	public static Env init_env(){
		var initial_env = new Env(null);

		//core functions
		var core_namespace = new LispCoreNamespace();
		for(var def : core_namespace.defs().entrySet()){
			initial_env.defineCoreFunction(def.getKey(), def.getValue());
		}

		return initial_env;
	}

}