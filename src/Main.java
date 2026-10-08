import exceptions.BaseException;
import namespaces.Core;
import types.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main{

	public static Evaluator evaluator;
	public static List<String> source_lines;

	public static void main(String[] args){
		evaluator    = new Evaluator();
		source_lines = new ArrayList<>();
		var scanner  = new Scanner(System.in);
		var rep_env = init_env();

		System.out.println("compiler repl test");
		System.out.println("══════════════════");

		while(true){
			System.out.printf("$repl:%s> ", source_lines.size() + 1);
			String in = scanner.nextLine();
			if(in.startsWith("exit")) return;
			if(in.isEmpty()) continue;
			source_lines.add(in);
			read_eval_print(in, rep_env, source_lines.size() - 1);
		}
	}

	public static void read_eval_print(String in, Env repl_env, int line_offset){
		try{
			var ast = new Reader().readString(in, line_offset);
			var evaluated_ast = ast.stream().map(
				lisp_type -> evaluator.evaluate(
					lisp_type, repl_env, ast.getFirst().token()
			)).toList();
			final var out = new Printer().printString(
				new ArrayList<>(evaluated_ast)
			);
			if(!out.isEmpty()){
				final var color_info = "\u001B[36m";
				final var color_reset = "\u001B[0m";
				final var out_prefix = "↪ ";
				System.out.println(out_prefix + color_info + out + color_reset);
			}
		}catch(BaseException e){
			print_exception(e);
		}
	}

	public static void print_exception(BaseException e){
		// TODO: we should make sure we print the surrounding context
		final var line = source_lines.get(
			e.span().from().line()
		);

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
			from.line() + 1,
			from.column() + 1,
			e.getMessage()
		);

		// NOTE: we replace tabs to print more nicely, and ensure that the
		//       pointer to error aligns properly
		System.err.println(line.replace("\t", " "));
		System.err.printf(
			"%s%s%s\n",
			" ".repeat(cols_before),
			"^", //TODO: check edge
			"~".repeat(Math.max(0, cols_after - 1))
		);

		//stack trace
		if(!evaluator.stack_trace().isEmpty()){
			System.err.println("stack trace:");
			System.err.println("─┬──────────");
			final var stack_trace = evaluator.stack_trace().iterator();
			while(stack_trace.hasNext()){
				final var stack_frame = stack_trace.next();
				final var symbol_prefix = stack_trace.hasNext()
					? "├─►"
					: "╰─►";
				System.err.printf(
					" %s %s (%d:%d)\n",
					symbol_prefix,
					stack_frame.str(),
					stack_frame.span().from().line() + 1,
					stack_frame.span().from().column() + 1
				);
			}
		}

		System.err.flush();
		System.out.println(); // idk why flush doesn't work here
	}

	public static Env init_env(){
		var initial_env = new Env(null);

		//core functions
		var core_namespace = new Core();
		for(var def : core_namespace.defs().entrySet()){
			initial_env.defineCoreFunction(def.getKey(), def.getValue());
		}

		return initial_env;
	}

}