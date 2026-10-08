package tokenization;

import exceptions.MissingCloseDoubleQuoteException;
import exceptions.MissingCloseParensException;
import exceptions.MissingCloseSingleQuoteException;
import exceptions.SyntaxErrorException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Set;

public class Lexer{

	private enum State {
		START,
		IN_SYMBOL,
		IN_CHAR,
		IN_STRING,
		IN_COMMENTS,
	}

	private State state;
	final private ArrayList<String> lines;

	//tokens
	private StringBuilder buffer; //content of the currently parsed token
	final private ArrayList<Token> tokens;

	private int current_line;
	private int current_pos;
	private int token_line;
	private int token_pos;

	// this is only for the tokens being output from here,
	// so that the repl can store the lines and append new asts
	// TODO: probably not ideal
	private final int token_line_offset;

	//TODO: these sets of symbols are all over the code
	final private Set<Character> delimiters = Set.of(
		'\t', '\r', '\n', ' ', '[', ']', '(', ')', '\'', ',',
		'"', ';', '{', '}'
	);

	public Lexer(String input, int token_line_offset){

		this.token_line_offset = token_line_offset;
		this.lines = new ArrayList<>(
			Arrays.stream(input.split("\n")).toList()
		);
		this.current_line = 0;
		this.current_pos  = 0;
		this.token_line   = 0;
		this.token_pos    = 0;
		this.state        = State.START;
		this.buffer       = new StringBuilder();
		this.tokens       = new ArrayList<>();
	}

	public void submit_buffer(TokenType token_type){
		if(buffer.isEmpty()) return;
		if(token_type != TokenType.COMMENT){
			tokens.add(new Token(
				buffer.toString(),
				token_type,
				new SourceSpan(
					new SourcePos(token_line + token_line_offset, token_pos),
					new SourcePos(current_line + token_line_offset, current_pos)
				)
			));
		}
		buffer = new StringBuilder(); //Reset buffer
		token_line = current_line;
		token_pos = current_pos;
	}

	private void tokenize_line(String line){
		var length = line.length();
		while(current_pos < length){
			var prev_char = (current_pos - 1 < 0) ? ' ' :  line.charAt(current_pos - 1);
			var curr_char = line.charAt(current_pos);
			var next_char = (current_pos < length - 1)
				? line.charAt(current_pos + 1) : ' ';
			switch(this.state){
				case START -> {
					switch(curr_char){
						case '\t','\f','\n','\r',' ',',',';' -> {
						}
						case '"' -> {
							buffer.append(curr_char);
							state = State.IN_STRING;
						}
						case '\'' -> {
							buffer.append(curr_char);
							state = State.IN_CHAR;
						}
						case '/' -> {
							if(next_char == '/'){
								buffer.append(curr_char);
								state = State.IN_COMMENTS;
							}
						}
						case '(' -> {
							buffer.append(curr_char);
							this.submit_buffer(TokenType.OPEN_PARENS);
						}
						case ')' -> {
							buffer.append(curr_char);
							this.submit_buffer(TokenType.CLOSE_PARENS);
						}
						case '[' -> {
							buffer.append(curr_char);
							this.submit_buffer(TokenType.OPEN_BRACKETS);
						}
						case ']' -> {
							buffer.append(curr_char);
							this.submit_buffer(TokenType.CLOSE_BRACKETS);
						}
						case '{' -> {
							buffer.append(curr_char);
							this.submit_buffer(TokenType.OPEN_CURLY);
						}
						case '}' -> {
							buffer.append(curr_char);
							this.submit_buffer(TokenType.CLOSE_CURLY);
						}
						default -> {
							buffer.append(curr_char);
							state = State.IN_SYMBOL;
						}
					}
					token_pos = current_pos;
					current_pos++;
				}

				case IN_SYMBOL -> {
					if(this.delimiters.contains(curr_char)){
						this.submit_buffer(TokenType.SYMBOL);
						state = State.START;
					}else{
						buffer.append(curr_char);
						current_pos++;
					}
				}

				case IN_CHAR -> {
					buffer.append(curr_char);
					current_pos++;
					if(curr_char == '\'' && prev_char != '\\'){
						this.submit_buffer(TokenType.CHAR);
						this.state = State.START;
					}
				}

				case IN_STRING -> {
					buffer.append(curr_char);
					current_pos++;
					if(curr_char == '"' && prev_char != '\\'){
						this.submit_buffer(TokenType.STRING);
						this.state = State.START;
					}
				}

				case IN_COMMENTS -> {
					if(curr_char == '\n'){
						this.submit_buffer(TokenType.COMMENT);
						this.state = State.START;
					}else{
						buffer.append(curr_char);
						current_pos++;
					}
				}
			}
		}
	}

	public ArrayList<Token> tokenize() throws IllegalArgumentException{
		tokens.clear();

		while(!lines.isEmpty()){
			current_pos = 0;
			token_line = current_line;
			token_pos = current_pos;

			var line = lines.removeFirst();
			tokenize_line(line);
			current_line++;
		}


		final var last_span = new SourceSpan(
			new SourcePos(token_line + token_line_offset, token_pos),
			new SourcePos(current_line + token_line_offset, current_pos)
		);

		//if we don't do this we risk skipping the last one!
		switch(state) {
			case IN_SYMBOL   -> submit_buffer(TokenType.SYMBOL);
			case IN_COMMENTS -> submit_buffer(TokenType.COMMENT);
			case START       -> {}
			case IN_STRING   -> throw new MissingCloseDoubleQuoteException(last_span);
			case IN_CHAR     -> throw new MissingCloseSingleQuoteException(last_span);
		}

		return tokens;
	}


}
