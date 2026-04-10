package com;

import java.util.Scanner;

public class Main {
	public static void main(String[] args) {
		System.out.println("*********************");
		System.out.println("Welcome to BookMyRide");
		System.out.println("*********************");
		
		Database db = new Database();
		Scanner scanner = new Scanner(System.in);
		
		while(true) {
			System.out.println("Select Source City");
			for(int i = 0; i < db.source.length; i++) {
				System.out.println((i+1) + ". " + db.source[i]);
			}
			int source = scanner.nextInt();
			
			for(int i = 0; i < db.destination.length; i++) {
				System.out.println((i+1) + ". " + db.destination[i]);
			}
			int destination = scanner.nextInt();
			
			if(source == destination) {
				System.out.println("Source and Destination cannot be same");
			}
			else if(source > db.source.length || destination > db.destination.length) {
				System.out.println("Wrong choice");
			}
			else if(db.available[source-1][destination-1] == 0) {
				System.out.println("No ticket available between " + db.source[source-1] + " and " + db.destination[destination-1]);
			}
			else {
				System.out.println("Available tickets: " + db.available[source-1][destination-1]);
				Traveller traveller = new Traveller();
				System.out.println("Enter the travellers name");
				scanner.nextLine();
				traveller.setName(scanner.nextLine());
				
				System.out.println("Enter the travellers age");
				traveller.setAge(scanner.nextDouble());
				
				System.out.println("Enter the travellers email");
				traveller.setEmail(scanner.next());
				
				System.out.println("Enter the travellers mobile");
				traveller.setMobile(scanner.nextLong());
				
				System.out.println("Enter the travellers gender");
				traveller.setGender(scanner.next());
				
				System.out.println("Enter the travellers date");
				scanner.nextLine();
				traveller.setDate(scanner.nextLine());
				
				System.out.println("Ticket booked successfully");
				db.available[source-1][destination-1] = db.available[source-1][destination-1] - 1;
							
			}
		}
	}
}
