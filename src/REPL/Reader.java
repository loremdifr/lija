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
		//TODO: we should never try to convert a string to a value,
		//      the reader deals with tokens!
		//      so instead we want a map
//		return Expr.string_to_value(curr_token.str());
		return switch(curr_token.type()){
			//TODO:
			case WHITESPACE -> null;
			case SEPARATOR -> null;
			case SEPARATOR_COMMA -> null;
			case SEPARATOR_SEMICOLON -> null;
			case PARENS_OPEN -> null;
			case PARENS_CLOSE -> null;
			case BRACKET_OPEN -> null;
			case BRACKET_CLOSE -> null;
			case BRACE_OPEN -> null;
			case BRACE_CLOSE -> null;
			case COMMENT_LINE -> null;
			case COMMENT_BLOCK -> null;
			case COMMENT_FORM -> null;
			case OPERATOR_ADD -> null;
			case OPERATOR_SUB -> null;
			case OPERATOR_MUL -> null;
			case OPERATOR_DIV -> null;
			case OPERATOR_MOD -> null;
			case OPERATOR_AND -> null;
			case OPERATOR_OR -> null;
			case OPERATOR_NOT -> null;
			case OPERATOR_GT -> null;
			case OPERATOR_GTE -> null;
			case OPERATOR_LT -> null;
			case OPERATOR_LTE -> null;
			case OPERATOR_EQ -> null;
			case OPERATOR_NEQ -> null;
			case CHAR -> null;
			case STRING -> null;
			case INT -> null;
			case FLOAT -> null;
			case TRUE -> null;
			case FALSE -> null;
			case NULL -> null;
			case SYMBOL -> null;
		};
	}

}
