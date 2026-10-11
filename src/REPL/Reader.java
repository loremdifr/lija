package REPL;

import exceptions.BraceMismatchException;
import exceptions.InvalidSymbolException;
import exceptions.SyntaxErrorException;
import tokenization.*;
import types.*;

import java.rmi.UnexpectedException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final public class Reader{

	static private List<Token> tokens;
	static private int token_index;

	static private final Deque<BraceToken> brace_stack;

	static private final Set<String> digits;
	static private final Set<String> alphabets;

	static {
		tokens = new ArrayList<>();
		token_index = 0;
		brace_stack = new ArrayDeque<>();

		digits = Set.of("0","1","2","3","4","5","6","7","8","9");

		//valid characters are the alphabets, emojis, and underscore
		alphabets = Stream.concat(
			IntStream.rangeClosed(0, Character.MAX_CODE_POINT)
				.filter((codepoint) -> Character.isLetter(codepoint) || Character.isEmoji(codepoint))
				.mapToObj(Character::toString),
			Stream.of(
				"_",
				".",  //TODO: allowed dot until we add proper modules!
				"+", "-", "*", "/", "%",
				"&&", "||", "!", "=",
				"<", ">", "<=", ">=", "==", "!="
			)
		).collect(Collectors.toSet());

	}

	private Reader(){
		throw new UnsupportedOperationException(
			"this class is static no need to instantiate."
		);
	}

	static public ArrayList<BaseType> parse_string(
		String str, int token_line_offset
	) throws SyntaxErrorException {
		token_index = 0;
		tokens      = new Lexer(str, token_line_offset).tokenize();

		//parse tokens
		final var types_list = new ArrayList<BaseType>();
		while(token_index < tokens.size()){
			types_list.add(read_form());
		}
		return types_list;
	}

	static private Token next() throws IndexOutOfBoundsException{
		return tokens.get(token_index++);
	}

	static private Token peek() throws IndexOutOfBoundsException{
		return tokens.get(token_index);
	}

	static private BaseType read_form() throws SyntaxErrorException{
		final var curr_token = peek();

		return switch(curr_token){
			case BraceToken t -> read_list(t);
			default -> read_atom();
		};
	}

	static private ListType read_list(BraceToken brace_token)
	throws SyntaxErrorException {
		try{
			if(brace_token.brace_direction() != BraceDir.OPEN){
				brace_stack_pop(brace_token);
//				throw new BraceMismatchException();
			}
			//skip open braces and push to brace_stack
			brace_stack_push(brace_token);
			next();

			final var list = new ListType(peek(), brace_token.brace_type());
			while(true){
				if(peek() instanceof BraceToken t &&
				t.brace_direction() == BraceDir.CLOSE){
					//skip close parens and pop brace_stack
					brace_stack_pop(t);
					next();
					break;
				}
				list.push(read_form());
			}
			return list;

		}catch(IndexOutOfBoundsException e){
			final var last_brace = brace_stack.pop();
			throw new BraceMismatchException(
				last_brace, null, last_brace.span());
		}
	}

	static private BaseType read_atom(){
		final var curr_token = next();
		final var token_str = curr_token.str();

		// try reserved word first
		final var reserved_word = ReservedWord.fromString(token_str);
		if(reserved_word != null){
			 return new ReservedWordType(curr_token, reserved_word);
		}

		return switch(token_str){
			case "nil"   -> new NullType(curr_token);
			case "true"  -> new TrueType(curr_token);
			case "false" -> new FalseType(curr_token);
			case String s when isInteger(s) -> new IntegerType(curr_token);
			case String s when isFloat(s)   -> new FloatType(curr_token);
			case String s when isString(s)  -> new StringType(curr_token);
			case String s when isSymbol(s)  -> new SymbolType(curr_token);
			default -> throw new InvalidSymbolException(curr_token.span());
		};
	}

	static private boolean isInteger(String text){
		final int text_size = text.length();
		for(int i = 0; i < text_size; i++){
			final var curr_char = text.substring(i, i+1);
			if(!digits.contains(curr_char)){
				//first char can be a "-", but cannot be the only one!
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

	static private void brace_stack_push(BraceToken open_brace){
		brace_stack.push(open_brace);
	}

	static private void brace_stack_pop(BraceToken received){
		try{
			final var expected = brace_stack.pop();
			if(expected.brace_type() == received.brace_type()) return; // all good!
			//they don't match!
			throw new BraceMismatchException(
				expected,
				received,
				new SourceSpan(expected.span().from(), received.span().to())
			);
		}catch(NoSuchElementException e){
			//there wasn't even a brace there..
			throw new BraceMismatchException(
				null,
				received,
				received.span()
			);
		}
	}

}
