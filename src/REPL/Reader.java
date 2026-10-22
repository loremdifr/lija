package REPL;

import exceptions.BraceMismatchException;
import exceptions.SyntaxErrorException;
import grammar.Expr;
import grammar.Operator;
import grammar.SyntacticRule;
import tokenization.*;
import values.*;
import static values.Value.*;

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

		//TODO: decouple lexer from parser
		token_index = 0;
		tokens      = new Lexer(str, token_line_offset).tokenize();

		//parse tokens
		final var values_list = new ArrayList<Value>();
		while(token_index < tokens.size()){
			values_list.add(read_form());
		}
		//filter the nulls
		values_list.removeIf(Objects::isNull);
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
			//TODO: do we just ignore these?
			case WHITESPACE -> null;
			case COMMENT_LINE -> null;
			case COMMENT_BLOCK -> null;
			case COMMENT_FORM -> null;
			case SEPARATOR -> null;
			case SEPARATOR_COMMA -> null;
			case SEPARATOR_SEMICOLON -> null;

			//braces
			//TODO: these are syntax errors here no?
			case PARENS_OPEN -> null;
			case PARENS_CLOSE -> null;
			case BRACKET_OPEN -> null;
			case BRACKET_CLOSE -> null;
			case BRACE_OPEN -> null;
			case BRACE_CLOSE -> null;

			//operators
			case OPERATOR_ADD -> new OperatorValue(Operator.ADD);
			case OPERATOR_SUB -> new OperatorValue(Operator.SUBTRACT);
			case OPERATOR_MUL -> new OperatorValue(Operator.MULTIPLY);
			case OPERATOR_DIV -> new OperatorValue(Operator.DIVIDE);
			case OPERATOR_MOD -> new OperatorValue(Operator.MODULO);
			case OPERATOR_AND -> new OperatorValue(Operator.AND);
			case OPERATOR_OR -> new OperatorValue(Operator.OR);
			case OPERATOR_NOT -> new OperatorValue(Operator.NOT);
			case OPERATOR_GT -> new OperatorValue(Operator.IS_GREATER);
			case OPERATOR_GTE -> new OperatorValue(Operator.IS_GREATER_OR_EQUAL);
			case OPERATOR_LT -> new OperatorValue(Operator.IS_LESS);
			case OPERATOR_LTE -> new OperatorValue(Operator.IS_LESS_OR_EQUAL);
			case OPERATOR_EQ -> new OperatorValue(Operator.IS_EQUAL);
			case OPERATOR_NEQ -> new OperatorValue(Operator.IS_NOT_EQUAL);

			//literals
			case CHAR -> null; //new CharValue(curr_token.str()); //TODO:
			case STRING -> new StringValue(curr_token.str());
			case INT -> new IntValue(curr_token.str());
			case FLOAT -> new FloatValue(curr_token.str());
			case TRUE -> new BoolValue(true);
			case FALSE -> new BoolValue(false);
			case NULL -> new NullValue();
			case SYMBOL -> new SymbolValue(curr_token.str());
		};
	}

}
