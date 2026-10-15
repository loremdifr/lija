package values;

//import etc.ContainerType;

import etc.ID;

import java.util.*;
import java.util.function.Function;

public record ListValue(
	long id,
	List<Value> values
) implements Value, Iterable<Value>{

	public ListValue(){
		this(ID.next(), new ArrayList<>());
	}

	public ListValue(Value[] values){
		this();
		Collections.addAll(this.values, values);
	}

	public ListValue(List<Value> values){
		this();
		this.values.addAll(values);
	}

	public Value getFirst(){ return values.getFirst(); }
	public Value getLast(){ return values.getLast(); }

	public ListValue exceptTheFirstOne(){
		var new_list = new ArrayList<>(values);
		new_list.removeFirst();
		return new ListValue(new_list);
	}

	public ListValue exceptTheLastOne(){
		var new_list = new ArrayList<>(values);
		new_list.removeLast();
		return new ListValue(new_list);
	}

	public Map<Value, Value> toMap()
	throws IndexOutOfBoundsException{
		var map = new HashMap<Value, Value>();
		for(int i = 0; i < values.size(); i += 2){
			map.put(values.get(i), values.get(i + 1));
		}
		return map;
	}

	@Override
	public String toString(){
		var strings = new ArrayList<String>();
		for(Value lisp_type : values){
			strings.add(lisp_type.toString());
		}
		return "(" + String.join(" ", strings) + ")";
	}

	public ListValue map(Function<Value, Value> fn){
		return new ListValue(
			values.stream().map(fn).toList()
		);
	}

	public Value[] toArray(){
		//wild ass syntax..
		return values.toArray(Value[]::new);
	}

	public int size(){ return values.size(); }
	public boolean isEmpty(){ return values.isEmpty(); }

	@Override
	public Iterator<Value> iterator(){
		return new Iterator<>() {
			private int index = 0;

			@Override
			public boolean hasNext() {
				return index < values.size();
			}

			@Override
			public Value next(){
				if(!hasNext()){
					throw new NoSuchElementException();
				}
				return values.get(index++);
			}
		};
	}

	public Value get(int index){
		try{
			return values.get(index);
		}catch(IndexOutOfBoundsException e){
			return new NullValue();
		}
	}
}



//package values;
//
//import etc.ContainerType;
//
//import java.util.*;
//import java.util.function.Function;
//
//public class ListValue extends Value
//implements Iterable<Value>, ContainerType{
//	final private List<Value> list;
//
//	public ListValue(){
//		super();
//		this.list = new ArrayList<>();
//	}
//
//	public ListValue(List<Value> lisp_types){
//		this();
//		this.list.addAll(lisp_types);
//	}
//
//	public ListValue(Value[] lisp_types){
//		this();
//		Collections.addAll(this.list, lisp_types);
//	}
//
//	public Value getFirst(){ return list.getFirst(); }
//	public Value getLast(){ return list.getLast(); }
//
//	public ListValue exceptTheFirstOne(){
//		var new_list = new ArrayList<>(list);
//		new_list.removeFirst();
//		return new ListValue(new_list);
//	}
//
//	public ListValue exceptTheLastOne(){
//		var new_list = new ArrayList<>(list);
//		new_list.removeLast();
//		return new ListValue(new_list);
//	}
//
//	public Map<Value, Value> toMap()
//	throws IndexOutOfBoundsException{
//		var map = new HashMap<Value, Value>();
//		for(int i = 0; i < list.size(); i += 2){
//			map.put(list.get(i), list.get(i + 1));
//		}
//		return map;
//	}
//
//	@Override
//	public String toString(){
//		var strings = new ArrayList<String>();
//		for(Value lisp_type : list){
//			strings.add(lisp_type.toString());
//		}
//		return "(" + String.join(" ", strings) + ")";
//	}
//
//	public ListValue map(Function<Value, Value> fn){
//		return new ListValue(
//			this.list.stream().map(fn).toList()
//		);
//	}
//
//	@Override
//	public boolean isEmpty(){ return list.isEmpty(); }
//
//	@Override
//	public int count(){ return list.size(); }
//
//	public Value[] toArray(){
//		//wild ass syntax..
//		return this.list.toArray(Value[]::new);
//	}
//
//	public int size(){
//		return this.list.size();
//	}
//
//	@Override
//	public Iterator<Value> iterator(){
//		return new Iterator<>() {
//			private int index = 0;
//
//			@Override
//			public boolean hasNext() {
//				return index < list.size();
//			}
//
//			@Override
//			public Value next(){
//				if(!hasNext()){
//					throw new NoSuchElementException();
//				}
//				return list.get(index++);
//			}
//		};
//	}
//
//	public Value get(int index){
//		try{
//			return list.get(index);
//		}catch(IndexOutOfBoundsException e){
//			return new NullValue();
//		}
//	}
//}
