package REPL;

import exceptions.BaseException;
import grammar.Expr;
import values.*;
import values.Value.*;

import java.util.ArrayList;
import java.util.List;

final public class Printer{

	private Printer(){
		throw new UnsupportedOperationException(
			"this class is static no need to instantiate."
		);
	}

	static public String print_ast(ArrayList<Value> values){
		var str_builder = new StringBuilder();
		for(Value value : values){
			str_builder.append(Expr.value_to_string(value));
		}
		return str_builder.toString();
	}

	static public void print_exception(List<String> source_lines, BaseException e){
		// TODO: we should make sure we print the surrounding context

		//TODO: the stack can be empty if the exception comes from the reader!
		//TODO: grab the binding definition?

		//check if the evaluator stack is empty
		//otherwise check if the reader stack is empty
		final var top_stack_frame   = Evaluator.top_stack_frame();
		final var reader_last_token = Reader.get_last_token();
		final var source_span       = top_stack_frame == null
			? reader_last_token.span() : top_stack_frame;

		final var line = source_lines.get(
			source_span.from().line()
		);

		//error highlight
		final var from = source_span.from();
		final var to   = source_span.to();
		final var in_same_line = to.line() == from.line();
		final var cols_before  = from.column();
		final var cols_after   = in_same_line
			? to.column() - cols_before
			: line.length() - cols_before;

		System.err.printf(
			"(ᵕ꩜ᯅ꩜) error [%s] @ %d:%d:\n",
			e,
			from.line() + 1,
			from.column() + 1

		);

		final var left_margin = " %s %s";
		final var line_number = "" + (from.line() + 1);
		final var empty_line_number = " ".repeat(line_number.length());

		System.err.printf(left_margin, empty_line_number, "╭");
		System.err.println("─".repeat(18));
		System.err.printf(left_margin, line_number, "│ ");

		// NOTE: we replace tabs to print more nicely, and ensure that the
		//       pointer to error aligns properly
		System.err.println(line.replace("\t", " "));
		System.err.printf(left_margin, empty_line_number, "│ ");
		System.err.printf(
			"%s%s%s %s\n",
			" ".repeat(cols_before),
			"^", //TODO: check edge
			"~".repeat(Math.max(0, cols_after - 1)),
			e.getMessage()
		);

		//stack trace
		if(!Evaluator.stack_trace().isEmpty()){
			final var stack_trace = Evaluator.stack_trace().iterator();
			int stack_counter = 1;

			System.err.println();
			System.err.println("(╭ರ_•́)? stack trace:");

			while(stack_trace.hasNext()){
				final var stack_frame = stack_trace.next();
				System.err.printf(
					" %s⤷ %s (%d:%d)\n",
					" ".repeat(stack_counter++),
					source_lines.get(
						stack_frame.from().line()
					),
					stack_frame.from().line() + 1,
					stack_frame.from().column() + 1
				);
			}
		}

		System.err.flush();
		System.out.println(); // idk why flush doesn't work here
		System.out.println();
	}

}
