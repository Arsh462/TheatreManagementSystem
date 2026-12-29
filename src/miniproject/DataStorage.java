package miniproject;

import java.util.*;
import java.io.*;

public class DataStorage {
	static String fileName = "screens.csv";

	public static void main(String[] args) {
		PriorityQueue<Integer> pq = new PriorityQueue<>();
		pq.add(40);
		pq.add(20);
		pq.add(30);
		pq.add(10);
		pq.add(50);
		pq.add(5);
		System.out.println(pq);
		pq.remove(50);
		System.out.println(pq);
	}

}
