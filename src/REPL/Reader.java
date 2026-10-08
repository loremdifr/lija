package REPL;

import exceptions.MissingCloseParensException;
import exceptions.SyntaxErrorException;
import tokenization.Lexer;
import tokenization.Token;
import tokenization.TokenType;
import types.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Reader{

	static private List<Token> tokens;
	static private int token_index;

	static {
		tokens = new ArrayList<>();
		token_index = 0;
	}

	static public ArrayList<BaseType> read_string(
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

	static private Token next(){
		return tokens.get(token_index++);
	}

	static private Token peek(){
		return tokens.get(token_index);
	}

	static private Token prev(){
		return tokens.get(Math.max(0, token_index-1));
	}

	static private BaseType read_form() throws SyntaxErrorException{
		final var curr_token = peek();
		if(curr_token.type() == TokenType.OPEN_PARENS){
			return read_list();
		}
		return read_atom();
	}

	static private ListType read_list() throws SyntaxErrorException{
		next(); //skip open parens
		if(token_index >= tokens.size()){
			throw new MissingCloseParensException(
				prev().span()
			);
		}
		final var list = new ListType(peek());
		while(true){
			if(token_index >= tokens.size()){
				throw new MissingCloseParensException(
					list.token().span()
				);
			}
			if(peek().type() == TokenType.CLOSE_PARENS){
				next(); //skip close parens
				break;
			}
			list.push(read_form());
		}
		return list;
	}

	static private BaseType read_atom(){
		final var curr_token = next();
		final var token_str = curr_token.str();

		// try reserverd word first
		final var reserved_word = ReservedWord.fromString(token_str);
		if(reserved_word != null){
			 return new ReservedWordType(curr_token, reserved_word);
		}

		return switch(token_str){
			case "nil"   -> new NullType(curr_token);
			case "true"  -> new TrueType(curr_token);
			case "false" -> new FalseType(curr_token);
			case final String s when isInteger(s) -> new IntegerType(curr_token);
			case final String s when isFloat(s)   -> new FloatType(curr_token);
			case final String s when isString(s)  -> new StringType(curr_token);
			default -> new SymbolType(curr_token);
		};
	}

	static private boolean isInteger(String text){
		final var valid_chars = Set.of(
			'0','1','2','3','4','5','6','7','8','9'
		);
		for(int i = 0; i < text.length(); i++){
			final var curr_char = text.charAt(i);
			if(!valid_chars.contains(curr_char)) return false;
		}
		return true;
	}

	static private boolean isFloat(String text){
		final var valid_chars = Set.of(
			'0','1','2','3','4','5','6','7','8','9', '.'
		);
		for(int i = 0; i < text.length(); i++){
			final var curr_char = text.charAt(i);
			if(!valid_chars.contains(curr_char)) return false;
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
		//TODO:
		return false;
	}

	static private boolean isVector(String text){
		//TODO:
		return false;
	}

}
