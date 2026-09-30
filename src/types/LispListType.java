package types;

import tokenization.Token;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;

public class LispListType extends LispType{
	final private List<LispType> list;

	public LispListType(Token token){
		super(token);
		this.list = new ArrayList<>();
	}

	public LispListType(Token token, List<LispType> lisp_types){
		this(token);
		this.list.addAll(lisp_types);
	}

	public LispListType(Token token, LispType[] lisp_types){
		this(token);
		Collections.addAll(this.list, lisp_types);
	}

	public void push(LispType value){
		this.list.add(value);
	}

	public LispType popFront() throws NoSuchElementException{
		return this.list.removeFirst();
	}

	public LispType getFirst(){ return list.getFirst(); }

	public LispListType exceptTheFirstOne(){
		var new_list = this.list;
		new_list.removeFirst();
		return new LispListType(token, new_list);
	}

	@Override
	public String toString(){
		var strings = new ArrayList<String>();
		for(LispType lisp_type : list){
			strings.add(lisp_type.toString());
		}
		return "(" + String.join(" ", strings) + ")";
	}

	public LispListType map(Function<LispType, LispType> fn){
		return new LispListType(
			this.token(),
			this.list.stream().map(fn).toList()
		);
	}

	public boolean isEmpty(){
		return list.isEmpty();
	}

	public LispType[] toArray(){
		//wild ass syntax..
		return this.list.toArray(LispType[]::new);
	}

	public int size(){
		return this.list.size();
	}
}
