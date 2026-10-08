package exceptions;


import tokenization.SourceSpan;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;

public class ReadFileErrorException extends SyntaxErrorException{

	public ReadFileErrorException(IOException io_exception, SourceSpan span){
		super(io_exception_to_message(io_exception), span);
	}

	static private String io_exception_to_message(IOException io_exception){
		return switch(io_exception){
			case NoSuchFileException e -> "File not found: \"%s\"".formatted(e.getMessage());
			case AccessDeniedException e -> "Access denied: \"%s\"".formatted(e.getMessage());
//			case DirectoryIteratorException e -> "This is a directory, not a file: \"%s\"".formatted(e.getMessage());
//			case InvalidPathException e -> "invlaid path: \"%s\"".formatted(e.getMessage());
			case IOException e -> e.getMessage();
		};
	}
}
