package foundation;
import java.util.*;

public class Sample3 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
//		int testscore = 80;
//		int age =16;
		/*if(testscore>=60) {
			if(age<14)
			System.out.println("You are a honor student");
		}
		
		else {
			System.out.println("fail the exam");
		}*/
		
		
		// if....else if.... else
//		int testscore=90;
//		if(testscore>=90) {
//			System.out.println("A+");
//		}
//		
//		else if(testscore>=80) {
//			System.out.println("A");
//		}
//		else if (testscore>=70) {
//			System.out.println("B");
//		}
//		
//		else if (testscore>=60) {
//			System.out.println("C");
//		}
//		
//		else {
//			System.out.println("Fail the exam");
//		}
		
		//input from user
		Scanner s = new Scanner(System.in);
		System.out.println("Enter Number of Coffee bag");
		
		int no_of_bag = s.nextInt();
		if(no_of_bag>=100) {
			System.out.println("20% Discount");
		}
		else if(no_of_bag>=50) {
			System.out.println("10% discount");
		}
		else if(no_of_bag>=20) {
			System.out.println("5% discount");
		}
		else {
			System.out.println("no discount");
		}
		
		

	}

}
