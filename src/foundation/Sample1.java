package foundation;

import java.util.Scanner;



public class Sample1 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		Scanner s = new Scanner(System.in);
//		System.out.println("Enter number");
//		int num = s.nextInt();
		
//		if(num%2==0) {
//			System.out.println("Even number");
//		}
//		else {
//			System.out.println("Odd number");
//		}
		
//		switch(num%2) {
//		case 0:System.out.println("Even");
//		       break;
//		case 1: System.out.println("Odd");  
//		        break;
//		}
		
		
		System.out.println("Enter grade level ");
		String grade = s.next();
		switch(grade) {
		case "A+" : System.out.println("You are professional");
		            break;
		case "A" : System.out.println("You are master");
        break;
		case "B" : System.out.println("You are good");
        break;
		case "C" : System.out.println("You are not good");
        break;
		case "D" : System.out.println("You are bad");
        break;
        
        default :System.out.println("Wrong grade level");
		}
	}

}
