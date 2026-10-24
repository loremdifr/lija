package tokenization;

import grammar.LexerTable;

import java.util.*;

public class Lexer{

	private ArrayList<TokenType> matching_rules;
	final private ArrayList<String> lines;

	//tokens
	private String buffer; //content of the currently parsed token
	final private ArrayList<Token> tokens;

	private int current_line;
	private int curr_pos;
	private int token_line;
	private int token_pos;

	// NOTE: this is only for the tokens being output from here,
	// so that the repl can store the lines and append new asts
	// TODO: probably not ideal..?
	private final int token_line_offset;

	public Lexer(String input, int token_line_offset){

		this.token_line_offset = token_line_offset;
		this.lines = new ArrayList<>(
			Arrays.stream(input.split("\n")).toList()
		);
		this.current_line   = 0;
		this.curr_pos       = 0;
		this.token_line     = 0;
		this.token_pos      = 0;
		this.buffer         = "";
		this.tokens         = new ArrayList<>();
		this.matching_rules = new ArrayList<>();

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
			new SourcePos(token_line + token_line_offset, token_pos),
			new SourcePos(current_line + token_line_offset, curr_pos)
		);
	}

	private void submit_buffer(TokenType token_type){
		if(buffer.isEmpty()) return;

		tokens.add(new Token(
			buffer,
			token_type,
			get_span_from_buffer()
		));

		buffer     = "";
		token_line = current_line;
		token_pos  = curr_pos;
	}

	private void tokenize_line(String line){
		var length = line.length();
		while(curr_pos < length){
			//TODO: this should probably be by codepoint instead
			var curr_char = line.charAt(curr_pos);
			curr_pos++;

			final var new_buffer = buffer + curr_char;
			final var new_rules = LexerTable.matching_rules(new_buffer);

			if(new_rules.isEmpty() && !matching_rules.isEmpty()){
				// rules becoming empty means we need to submit
				// the previous buffer and reset.
				submit_buffer(LexerTable.resolve(buffer));
				//we have to go back and re add the char, and test that one!
				buffer += curr_char;
				matching_rules = LexerTable.matching_rules(buffer);
			}else{
				buffer = new_buffer;
				matching_rules = new_rules;
			}

		}
	}

	public ArrayList<Token> tokenize() throws IllegalArgumentException{
		tokens.clear();

		while(!lines.isEmpty()){
			curr_pos = 0;
			token_line = current_line;
			token_pos = curr_pos;

			// NOTE: the linebreak got eaten by the split, so we add it back
			//       because we use it to stop a comment!
			//       nice side-effect: avoids dealing with EOF,
			//       because last line always ends in \n
			final var line = lines.removeFirst() + '\n';
			tokenize_line(line);
			current_line++;
		}

		// if we don't do this we risk skipping the last one!
		if(!matching_rules.isEmpty()){
			submit_buffer(LexerTable.resolve(buffer));
			matching_rules.clear();
		}

		return tokens;
	}


}
