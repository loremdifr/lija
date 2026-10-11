package tokenization;

import exceptions.MissingCloseDoubleQuoteException;
import exceptions.MissingCloseSingleQuoteException;

import java.util.*;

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
	final private StringBuilder buffer; //content of the currently parsed token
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
		'"', ';', '{', '}', '-', '/', '+', '*', '%', '!', '&', '^'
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

		//TODO: we want commas and semicolons to be optional,
		//      but when they're used they're checked:
		//      (1 2 3 4 5) <- valid
		//      (1, 2, 3, 4, 5) (1, 2, 3, 4, 5,) <- valid
		//      (1, 2, 4 5 6) (1,, 2, 3,4,5) <- invalid
		//      semicolons are only allowed inside scopes, and follow the same rules:
		//      { 1; 2; 3; } { 1 2 3} { 1; 2; 3} <- all valid
		//      { 1; 2 3} {1 2; 3} { 1 ;; 2 3} <- all invalid
	}

	private SourceSpan get_span_from_buffer(){
		return new SourceSpan(
			new SourcePos(
				token_line + token_line_offset,
				token_pos
			),
			new SourcePos(
				current_line + token_line_offset,
				current_pos
			)
		);
	}

	private void submit_buffer(Token token){
		if(buffer.isEmpty()) return;

		if(token.type() != TokenType.COMMENT
		&& token.type() != TokenType.WHITESPACE){
			tokens.add(token);
		}

		buffer.setLength(0); //Reset buffer
		token_line = current_line;
		token_pos = current_pos;
	}

	private void submit_buffer(BraceType brace_type, BraceDir brace_dir){
		submit_buffer(new BraceToken(
			buffer.toString(),
			TokenType.BRACE,
			get_span_from_buffer(),
			brace_type,
			brace_dir
		));
	}

	private void submit_buffer(TokenType token_type){
		submit_buffer(new AtomToken(
			buffer.toString(),
			token_type,
			get_span_from_buffer()
		));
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
					buffer.append(curr_char);
					current_pos++;

					switch(curr_char){
						case '\t','\f','\n','\r',' ',',',';' ->
							submit_buffer(TokenType.WHITESPACE);
						case '(' -> submit_buffer(
							BraceType.PARENS,
							BraceDir.OPEN);
					 	case ')' -> submit_buffer(
							 BraceType.PARENS,
							BraceDir.CLOSE);
					 	case '[' -> submit_buffer(
							 BraceType.SQUARE,
							BraceDir.OPEN);
					 	case ']' -> submit_buffer(
							BraceType.SQUARE,
							BraceDir.CLOSE);
					 	case '{' -> submit_buffer(
							BraceType.CURLY,
							BraceDir.OPEN);
					 	case '}' -> submit_buffer(
							BraceType.CURLY,
							BraceDir.CLOSE);
						case '"'  -> state = State.IN_STRING;
						case '\'' -> state = State.IN_CHAR;
						case '/'  -> state = (next_char == '/')
							? State.IN_COMMENTS : State.IN_SYMBOL;
						default   -> state = State.IN_SYMBOL;
					}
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

			// NOTE: the linebreak got eaten by the split, so we add it back
			//       because we use it to stop a comment!
			final var line = lines.removeFirst() + '\n';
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
