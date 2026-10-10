package types;

import tokenization.BraceType;
import tokenization.Token;

import java.util.*;
import java.util.function.Function;

public class ListType extends BaseType
implements Iterable<BaseType>, ContainerType{
	final private List<BaseType> list;
	final private BraceType brace_type;

	public ListType(Token token, BraceType brace_type){
		super(token);
		this.list = new ArrayList<>();
		this.brace_type = brace_type;
	}

	public ListType(Token token, List<BaseType> lisp_types){
		this(token, BraceType.PARENS);
		this.list.addAll(lisp_types);
	}

	public ListType(Token token, BaseType[] lisp_types){
		this(token, BraceType.PARENS);
		Collections.addAll(this.list, lisp_types);
	}

	public void push(BaseType value){
		this.list.add(value);
	}


	public BraceType brace_type(){ return this.brace_type; }

	public BaseType getFirst(){ return list.getFirst(); }
	public BaseType getLast(){ return list.getLast(); }

	public ListType exceptTheFirstOne(){
		var new_list = new ArrayList<>(list);
		new_list.removeFirst();
		return new ListType(token, new_list);
	}

	public ListType exceptTheLastOne(){
		var new_list = new ArrayList<>(list);
		new_list.removeLast();
		return new ListType(token, new_list);
	}

	public Map<BaseType, BaseType> toMap()
	throws IndexOutOfBoundsException{
		var map = new HashMap<BaseType, BaseType>();
		for(int i = 0; i < list.size(); i += 2){
			map.put(list.get(i), list.get(i + 1));
		}
		return map;
	}

	@Override
	public String toString(){
		var strings = new ArrayList<String>();
		for(BaseType lisp_type : list){
			strings.add(lisp_type.toString());
		}
		return switch(brace_type){
			case PARENS -> "(" + String.join(" ", strings) + ")";
			case SQUARE -> "[" + String.join(" ", strings) + "]";
			case CURLY -> "{" + String.join(" ", strings) + "}";
		};
	}

	public ListType map(Function<BaseType, BaseType> fn){
		return new ListType(
			this.token(),
			this.list.stream().map(fn).toList()
		);
	}

	@Override
	public boolean isEmpty(){ return list.isEmpty(); }

	@Override
	public int count(){ return list.size(); }

	public BaseType[] toArray(){
		//wild ass syntax..
		return this.list.toArray(BaseType[]::new);
	}

	public int size(){
		return this.list.size();
	}

	@Override
	public Iterator<BaseType> iterator(){
		return new Iterator<>() {
			private int index = 0;

			@Override
			public boolean hasNext() {
				return index < list.size();
			}

			@Override
			public BaseType next(){
				if(!hasNext()){
					throw new NoSuchElementException();
				}
				return list.get(index++);
			}
		};
	}

	public BaseType get(int index){
		try{
			return list.get(index);
		}catch(IndexOutOfBoundsException e){
			return new NullType(token);
		}
	}
}
