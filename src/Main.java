import exceptions.LispException;
import types.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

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
		}catch(LispException e){
			// TODO: do we want a class like ExceptionFormatter  to handle this..?
			// TODO: we should make sure we print the surrounding context
			final var lines = Arrays.stream(in.split("\n")).toList();
			final var line  = lines.get(Math.max(0, e.getFrom().line() - 1));

			//error highlight
			final var in_same_line = e.getTo().line() == e.getFrom().line();
			final var cols_before  = e.getFrom().column();
			final var cols_after   = in_same_line
				? e.getTo().column() - cols_before
				: line.length() - cols_before;

			System.err.printf(
				"%s @ %d:%d: %s\n",
				e.getClass()
					.getSimpleName()
					.replace("Exception", ""),
				e.getFrom().line(),
				e.getFrom().column(),
				e.getMessage()
			);

			System.err.println(line);
			System.err.printf(
				"%s^%s\n",
				" ".repeat(cols_before),
				"~".repeat(Math.max(0, cols_after - 1))
			);
			System.out.println(); //TODO: it gets stuck without this, why.?
		}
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

	public static float lisp_type_to_float(BaseType lisp_type) {
		return switch(lisp_type){
			case IntegerType lit -> (float)lit.value();
			case FloatType lft   -> lft.value();
			case TrueType _      -> 1.0f;
			default -> 0.0f;
		};
	};

}