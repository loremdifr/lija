package REPL;

import etc.ID;
import exceptions.BraceMismatchException;
import exceptions.InvalidSymbolException;
import exceptions.SyntaxErrorException;
import grammar.GrammarRule;
import grammar.Operator;
import grammar.SpecialForm;
import tokenization.*;
import values.*;
import values.Value.*;
import values.StringValue;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final public class Reader{

	static private List<Token> tokens;
	static private int token_index;

	static private final Set<String> digits;
	static private final Set<String> alphabets;

	static private final Map<Long, SourceSpan> source_map;

	static {
		source_map = new HashMap<>();

		tokens = new ArrayList<>();
		token_index = 0;

		//TODO: this can all probably be done better

		digits = Set.of("0","1","2","3","4","5","6","7","8","9");

		//valid characters are the alphabets, emojis, and underscore
		alphabets = Stream.concat(
			IntStream.rangeClosed(0, Character.MAX_CODE_POINT)
				.filter((codepoint)
					-> Character.isLetter(codepoint)
					|| Character.isEmoji(codepoint))
				.mapToObj(Character::toString),
			Stream.of(
				"_",
				"."  //TODO: allowed dot until we add proper modules!
			)
		).collect(Collectors.toSet());

	}

	private Reader(){
		throw new UnsupportedOperationException(
			"this class is static no need to instantiate."
		);
	}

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
		final var grammar_rule = GrammarRule.from_string(
			curr_token.str()
		);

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
			throw new BraceMismatchException(
				expected_str, e.received()
			);
		}catch(IndexOutOfBoundsException e){
			throw new BraceMismatchException(
				expected_str, null
			);
		}

	 	return forms;
	}


	static private Value read_atom(Token curr_token)
	throws BraceMismatchException{
		final var token_str = curr_token.str();

		// is this an unexpected closing Brace?
		final var pairing_brace = GrammarRule.matching_pair(token_str);
		if(pairing_brace != null){
			throw new BraceMismatchException(
				null,
				token_str
			);
		}

		// try reserved words
		final var reserved_word = SpecialForm.from_string(token_str);
		if(reserved_word != null){
			 return new SpecialFormValue(token_str, reserved_word);
		}

		// try operators
		final var operator = Operator.from_string(token_str);
		if(operator != null){
			 return new OperatorValue(token_str, operator);
		}

		return switch(token_str){
			case "nil"   -> new NullValue();
			case "true"  -> new BoolValue(true);
			case "false" -> new BoolValue(false);
			case String s when isInteger(s) -> new IntValue(token_str);
			case String s when isFloat(s)   -> new FloatValue(token_str);
			case String s when isString(s)  -> new StringValue(token_str);
			case String s when isSymbol(s)  -> new SymbolValue(token_str);
			default -> throw new InvalidSymbolException();
		};
	}

	static private boolean isInteger(String text){
		final int text_size = text.length();
		for(int i = 0; i < text_size; i++){
			final var curr_char = text.substring(i, i+1);
			if(!digits.contains(curr_char)){
				//first char can be a "-", but only if there are more chars!
				if(i == 0 && text_size > 1 && curr_char.equals("-")) continue;
				return false;
			}
		}
		return true;
	}

	static private boolean isFloat(String text){
		final int text_size = text.length();
		boolean dot_found = false;
		for(int i = 0; i < text_size; i++){
			final var curr_char = text.substring(i, i+1);
			if(!digits.contains(curr_char)){
				//first char can be a "-", but cannot be the only one!
				if(i == 0 && text_size > 1 && curr_char.equals("-")) continue;

				//there should only ever be one "."
				if(curr_char.equals(".") && !dot_found){
					dot_found = true;
					continue;
				}

				//an "f" at the end is allowed, and ignored
				if(i == text_size-1
				&& curr_char.equalsIgnoreCase("f")){
					continue;
				}

				return false;
			}
		}
		return true;
	}

	static private boolean isString(String text){
		if(text.charAt(0) != '"') return false;
		if(text.charAt(text.length() - 1) != '"') return false;
		//TODO: unescaped double quotes inside become a syntax error..?
		return true;
	}

	static private boolean isSymbol(String text){
		for(int i = 0; i < text.length(); i++){
			final var curr_char = text.substring(i, i+1);
			if(!alphabets.contains(curr_char)){
				//numbers can appear in symbols after the first one
				if(i > 0 && digits.contains(curr_char)) continue;
				return false;
			}
		}
		return true;
	}

}
