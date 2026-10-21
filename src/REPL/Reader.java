package REPL;

import exceptions.BraceMismatchException;
import exceptions.SyntaxErrorException;
import grammar.Expr;
import grammar.SyntacticRule;
import tokenization.*;
import values.*;

import java.util.*;

final public class Reader{

	static private List<Token> tokens;
	static private int token_index;

	static private final Map<Value, SourceSpan> source_map;

	static {
		source_map = new WeakHashMap<>();
		tokens = new ArrayList<>();
		token_index = 0;
	}

	private Reader(){ throw new UnsupportedOperationException(); }

	static public Token get_last_token(){
		return tokens.get(Math.max(token_index - 1, 0));
	}

	static public SourceSpan get_source_span(Value val){
		return source_map.get(val);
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
		final var grammar_rule = SyntacticRule.from_token(curr_token);

		// no matching rule, read atom
		if(grammar_rule == null){
			final var atom = read_atom(curr_token);
			source_map.put(atom, curr_token.span());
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

		final var list = new ListValue(forms);
		source_map.put(list, curr_token.span());
		return list;
	}

	static private ArrayList<Value> read_until(TokenType expected){
	 	final var forms = new ArrayList<Value>();

		try{
			while(true){
				if(peek().type().equals(expected)){
					next(); //skip close parens
					break;
				}
				forms.add(read_form());
			}

		}catch(BraceMismatchException e){
			throw new BraceMismatchException(expected, e.received());
		}catch(IndexOutOfBoundsException e){
			throw new BraceMismatchException(expected, null);
		}

	 	return forms;
	}


	static private Value read_atom(Token curr_token)
	throws BraceMismatchException{

		// is this an unexpected closing Brace?
		final var pairing_brace = SyntacticRule.matching_pair(curr_token.type());
		if(pairing_brace != null){
			throw new BraceMismatchException(null, curr_token.type());
		}
		return Expr.string_to_value(curr_token.str());
	}

}
