package REPL;

import exceptions.BaseException;
import types.*;

import java.util.ArrayList;
import java.util.List;

final public class Printer{

	private Printer(){
		throw new UnsupportedOperationException(
			"this class is static no need to instantiate."
		);
	}

	static public String print_ast(ArrayList<BaseType> lisp_type_list){
		var str_builder = new StringBuilder();
		for(BaseType lisp_type : lisp_type_list){
			str_builder.append(lisp_type.toString());
		}
		return str_builder.toString();
	}

	static public void print_exception(List<String> source_lines, BaseException e){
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
//			"( ꩜ ᯅ ꩜;)"
			"( ╯'□')╯︵ error [%s] @ %d:%d: %s\n",
			e,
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
		if(!Evaluator.stack_trace().isEmpty()){
			System.err.println("stack trace:");
			System.err.println("─┬──────────");
			final var stack_trace = Evaluator.stack_trace().iterator();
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
}
