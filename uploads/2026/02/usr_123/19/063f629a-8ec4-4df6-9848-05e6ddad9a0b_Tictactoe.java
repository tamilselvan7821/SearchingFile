import java.util.*;
import java.util.Scanner;
public class Tictactoe{
	static Scanner scan=new Scanner(System.in);
	static int count=0;
	public static void printStructure(char []arr){
		System.out.println();
		System.out.println("Current Position :");
		System.out.println();
		System.out.printf("%s  |  %s  |  %s  \n",arr[0],arr[1],arr[2]);
		System.out.println("---+-----+----");
		System.out.printf("%s  |  %s  |  %s  \n",arr[3],arr[4],arr[5]);
		System.out.println("---+-----+----");
		System.out.printf("%s  |  %s  |  %s  \n",arr[6],arr[7],arr[8]);
		
	}
	public static void changePlayer(char []arr,char selection,String player){
		System.out.println();
		System.out.print(player+" Enter the position value : ");
		char target=scan.next().charAt(0);
		System.out.println();
		String temp="";
		String inputTemp=""+target;
		for(int i=0;i<arr.length;i++){
			temp+=arr[i];
		}
		if(target>='1'&&target<='9'&&temp.contains(inputTemp)){
			for(int i=0;i<arr.length;i++){
				if(target==arr[i])arr[i]=selection;
			}
			count++;
		}
		else{
			System.out.println("Please Enter the correcct Position value");
			changePlayer(arr,selection,player);
		}
	}
	public static boolean check(char arr[]){
		if((arr[0]=='x'&&arr[1]=='x'&&arr[2]=='x')||(arr[3]=='x'&&arr[4]=='x'&&arr[5]=='x')||(arr[6]=='x'&&arr[7]=='x'&&arr[8]=='x')||(arr[0]=='x'&&arr[3]=='x'&&arr[6]=='x')||(arr[1]=='x'&&arr[4]=='x'&&arr[7]=='x')||(arr[2]=='x'&&arr[5]=='x'&&arr[8]=='x')||(arr[0]=='x'&&arr[4]=='x'&&arr[8]=='x')||(arr[2]=='x'&&arr[4]=='x'&&arr[6]=='x')){
			return true;
		}
		else if((arr[0]=='o'&&arr[1]=='o'&&arr[2]=='o')||(arr[3]=='o'&&arr[4]=='o'&&arr[5]=='o')||(arr[6]=='o'&&arr[7]=='o'&&arr[8]=='o')||(arr[0]=='o'&&arr[3]=='o'&&arr[6]=='o')||(arr[1]=='o'&&arr[4]=='o'&&arr[7]=='o')||(arr[2]=='o'&&arr[5]=='o'&&arr[8]=='o')||(arr[0]=='o'&&arr[4]=='o'&&arr[8]=='o')||(arr[2]=='o'&&arr[4]=='o'&&arr[6]=='o')){
			return true;
		}
		return false;		
	}
	public static void winorLose(char arr[],char selection1,char selection2){
		while(count<9){
			if(count<9){
				String pla1="player 1 ";
				changePlayer(arr,selection1,pla1);
				printStructure(arr);
				if(check(arr)){
					System.out.println();
					System.out.println(pla1+" win the Game.....Congratulation!!!");	
					start();
					break;
				}
			}
			if(count<9){
				String pla2="player 2 ";
				changePlayer(arr,selection2,pla2);
				printStructure(arr);
				if(check(arr)){
					System.out.println();
					System.out.println(pla2+" win the Game.....Congratulation!!!");	
					start();
					break;
				}
			}
		}
		if(count>=9){
			System.out.println();
			System.out.println("Match Draw....");
			System.out.println();
			start();
		}
	}
	public static void start(){
		char selection1;char selection2=' ';
		count=0;
		char arr[]={'1','2','3','4','5','6','7','8','9'};
		System.out.println("Game Start press 1");
		System.out.println("Game Exit press 0");
		System.out.println();
		System.out.print("Enter the input : ");
		int in=scan.nextInt();
		System.out.println();
		if(in==1){
			System.out.print("player 1 Select Choice of 'x' or 'o' : ");
			selection1=scan.next().charAt(0);
			if(selection1=='x'||selection1=='o'){
				selection2=(selection1=='x')?'o':'x';
				System.out.println();
				System.out.println("Player 1 : "+selection1);
				System.out.println();
				System.out.println("Player 2 : "+selection2);
				System.out.println();
			}
			else{
				selection1='x';
				selection2='o';
				System.out.println();
				System.out.println("Your input is Invalid.so Automaticallly fixed.");
				System.out.println("player 1 = 'x' and player 2 = 'o'");				
			}
			printStructure(arr);
			winorLose(arr,selection1,selection2);			
		}
		else if(in==0){
			System.out.println("End the Game !");
		}
		else{
			System.out.println("Please Input the valid option");
			start();
		}
	}
	public static void main(String [] args){
		start();
	}
}