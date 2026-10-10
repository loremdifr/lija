import REPL.Evaluator;
import REPL.Printer;
import REPL.Reader;
import exceptions.BaseException;
import namespaces.Core;
import types.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main{

	//TODO: should this be a stack since I'm only ever operating at the top?
	public static List<String> source_lines;

	public static void main(String[] args){
		source_lines = new ArrayList<>();
		var scanner  = new Scanner(System.in);
		var rep_env  = init_env();

		System.out.println();
		System.out.println("( òᴗó)ↄ🥐 lija v0.1");
		System.out.println("~~~~~~~~~~~~~~~~~~~");
		System.out.println();

		//import the program core
//		print_prompt(-1);
//		System.out.println("evaluating core stuff...");
//		read_eval_print(
//			"(func run (file_path) (eval (str.parse (str.from_file file_path))))",
//			rep_env, 0
//		);

		//check arguments
//		print_prompt(-1);
//		System.out.println("checking args...");
		if(args.length == 0){
//			print_output("no args!");
		}else{
			// first arg is the file we expect, so grab that one
			//TODO: need to actually load this into the source_lines for the printer to show errors!
			final var file_path = args[0];
			print_output("running program: " + file_path);
			//source_lines.add(in); this doesnt work because the actual lines are inside the ast now!
			read_eval_print(
				"(run %s)".formatted('"'+file_path+'"'),
				rep_env, 0);

			//TODO: we want to set the other args in the environment
			//      and add a way for programs to use it
		}

		print_prompt(-1);
		System.out.println("...starting repl!");
		System.out.println();

		while(true){
			print_prompt(source_lines.size() + 1);
			String in = scanner.nextLine();
			if(in.startsWith("exit")) return;
			if(in.isEmpty()) continue;

			//TODO: the repl should actually only evaluate once the braces are balanced

			//TODO: idk if this should advance when the line had a syntax error?
			//      that kinda makes the repl have wrong code that cannot be fixed, no?

			source_lines.add(in);
			read_eval_print(in, rep_env, source_lines.size() - 1);
		}
	}

	public static void read_eval_print(String in, Env repl_env, int line_offset){
		try{
			var ast = Reader.parse_string(in, line_offset);
			var evaluated_ast = ast.stream().map(
				lisp_type -> Evaluator.evaluate(
					lisp_type, repl_env, ast.getFirst().token()
			)).toList();
			final var out = Printer.print_ast(
				new ArrayList<>(evaluated_ast)
			);
			print_output(out);
		}catch(BaseException e){
			Printer.print_exception(source_lines, e);
		}
	}

	public static void print_prompt(int line_number){
		final var prompt_template = "🥐%s› ";
		System.out.printf(prompt_template,
			line_number < 0 ? "" : ":" + line_number
		);

	}

	public static void print_output(String output){
		if(output.isEmpty()) return;
		final var color_info = "\u001B[36m";
		final var color_reset = "\u001B[0m";
		final var out_prefix = "↪ ";
		System.out.println(
			out_prefix + color_info + output + color_reset
		);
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