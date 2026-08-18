package foundation;

public class Sample2 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		int marks = 50;
		
		/*if(marks>=60) {
			System.out.println("Pass the exam");// the block
		}*/
		
		/*if(marks>=60) {
			System.out.println("Pass the exam");// the block
		}
		else {
			System.out.println("Fail the exam");// else block
		}*/
		
		//Nested if
		int p1=60,p2=70, p3=80;
		
		if(p1>=60) {
			if(p2>=60) {
				System.out.println("pass the exam p2");
				if(p3>=60) {
					System.out.println("pass the exam p3");
				}
				else {
					System.out.println("fail the exam p3");
				}
			}
			else {
				System.out.println("fail the exam p2");
			}
		}
		else {
			System.out.println("fail the exam");
		}

	}

}
