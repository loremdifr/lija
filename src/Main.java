import REPL.*;
import exceptions.BaseException;
import namespaces.Core;
import tokenization.Lexer;
import values.FunctionValue;
import values.Value;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main{

	//TODO: source lines should be somewhere else, reachable from printer
	//TODO: should this be a stack since I'm only ever operating at the top?
	public static List<String> source_lines;

	public static void main(String[] args) throws IOException{
		source_lines = new ArrayList<>();

		if(args.length == 0){
			System.out.println();
			System.out.println("( òᴗó)ↄ🥐 lija v0.1");
			System.out.println("~~~~~~~~~~~~~~~~~~~");
			System.out.println();
			repl();
		}else{
			//TODO: we want to set the other args in the environment
			//      and add a way for programs to use it
			final var file_path = Path.of(args[0]);
			run_from_file(file_path);
		}
	}

	public static void run_from_file(Path file_path) throws IOException{
		final var file_content = Files.readString(file_path);
		source_lines.addAll(List.of(
			file_content.split("\n")
		));

		read_eval_print(file_content, init_env(), 0);
	}

	public static void repl(){
		var scanner = new Scanner(System.in);
		var rep_env = init_env();
		while(true){
			print_prompt(source_lines.size() + 1);
			String in = scanner.nextLine();
			if(in.startsWith("exit")
			|| in.startsWith("quit")){
				print_output("( óᴗò)ゞ ~bye");
				return;
			}
			if(in.isEmpty()) continue;

			//TODO: the repl should actually only evaluate once the braces are balanced

			source_lines.addLast(in);
			read_eval_print(in, rep_env, source_lines.size() - 1);
		}
	}

	public static void read_eval_print(String in, Env repl_env, int line_offset){
		try{
			final var tokens = new Lexer(in, line_offset).tokenize();
			for(var token : tokens){
				print_output(token.toString());
			}

			/*
			final var ast = Parser.parse_tokens(tokens);
			//TODO: simplify these by having the checker and evaluator
			//      loop over the list
			final var checked_ast = ast.stream().map(
				lisp_type -> TypeChecker.check(
					lisp_type, repl_env
			)).toList();

			final var evaluated_ast = checked_ast.stream().map(
				lisp_type -> Evaluator.evaluate(
					lisp_type, repl_env
			)).toList();

			final var out = Printer.print_ast(
				new ArrayList<>(evaluated_ast)
			);

			print_output(out);

			//*/

		}catch(BaseException e){
			Printer.print_exception(source_lines, e);
			// when lines have exceptions in the repl,
			// we remove them from the "source"
			// TODO: should we check at which line there was an error and remove to there?
			source_lines.removeLast();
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
			initial_env.define_symbol(
				def.getKey(),
				new FunctionValue(def.getValue())
			);
		}

		return initial_env;
	}

}
