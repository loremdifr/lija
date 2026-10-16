package REPL;

import etc.ID;
import exceptions.BraceMismatchException;
import exceptions.SyntaxErrorException;
import grammar.Expr;
import grammar.GrammarRule;
import tokenization.*;
import values.*;
import values.Value.*;

import java.util.*;

final public class Reader{

	static private List<Token> tokens;
	static private int token_index;

	static private final Map<Long, SourceSpan> source_map;

	static {
		source_map = new HashMap<>();
		tokens = new ArrayList<>();
		token_index = 0;
	}

	private Reader(){ throw new UnsupportedOperationException(); }

	static public SourceSpan get_source_span(Value val){
		return source_map.get(val.id());
	}

	static public ArrayList<Value> parse_string(
		String str, int token_line_offset
	) throws SyntaxErrorException {
		token_index = 0;
		tokens      = new Lexer(str, token_line_offset).tokenize();

		//parse tokens
		final var values_list = new ArrayList<Value>();
		while(token_index < tokens.size()){
			values_list.add(read_form());
		}
		return values_list;
	}

	static private Token next()
	throws IndexOutOfBoundsException{
		return tokens.get(token_index++);
	}

	static private Token peek()
	throws IndexOutOfBoundsException{
		return tokens.get(token_index);
	}

	static private Value read_form()
	throws SyntaxErrorException{
		final var curr_token = next();

		// try grammar rules
		final var grammar_rule = GrammarRule.from_string(curr_token.str());

		// no matching rule, read atom
		if(grammar_rule == null){
			final var atom = read_atom(curr_token);
			source_map.put(atom.id(), curr_token.span());
			return atom;
		}

		//matched rule, prepend expansion
		final var forms = new ArrayList<Value>();
		if(grammar_rule.expands_to() != null){
			//TODO: not good
			forms.add(grammar_rule.to_type(curr_token));
		}

		if(grammar_rule.end() == null){
			forms.add(read_form());
		}else {
			//NOTE: by not passing the curr_token to this function in any way,
			//      we're discarding the opening brace
			forms.addAll(read_until(grammar_rule.end()));
		}

		final var list = new ListValue(ID.next(), forms);
		source_map.put(list.id(), curr_token.span());
		return list;
	}

	static private ArrayList<Value> read_until(String expected_str){
	 	final var forms = new ArrayList<Value>();

		try{
			while(true){
				if(peek().str().equals(expected_str)){
					next(); //skip close parens
					break;
				}
				forms.add(read_form());
			}

		}catch(BraceMismatchException e){
			throw new BraceMismatchException(expected_str, e.received());
		}catch(IndexOutOfBoundsException e){
			throw new BraceMismatchException(expected_str, null);
		}

	 	return forms;
	}


	static private Value read_atom(Token curr_token)
	throws BraceMismatchException{
		final var token_str = curr_token.str();

		// is this an unexpected closing Brace?
		final var pairing_brace = GrammarRule.matching_pair(token_str);
		if(pairing_brace != null){
			throw new BraceMismatchException(null, token_str );
		}
		return Expr.string_to_value(token_str);
	}

}
