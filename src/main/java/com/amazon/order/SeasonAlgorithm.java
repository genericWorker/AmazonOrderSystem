

import java.util.Scanner;
public class SeasonAlgorithm {
public static void main(String[] args) {
Scanner in = new Scanner(System.in);
while (true) {
System.out.print("Enter month (1–12) or q to quit: ");
String input = in.nextLine().toLowerCase();
if (input.equals("q")) {
System.out.println("Goodbye!");
break;
}
int month = Integer.parseInt(input);
System.out.print("Enter day: ");
int day = Integer.parseInt(in.nextLine());
String season;
if (month >= 1 && month <= 3) {
season = "Winter";
} else if (month >= 4 && month <= 6) {
season = "Spring";
} else if (month >= 7 && month <= 9) {
season = "Summer";
} else if (month >= 10 && month <= 12) {
season = "Fall";
} else {
System.out.println("Invalid month.");
continue;
}
if (month % 3 == 0 && day >= 21) {
if (season.equals("Winter")) {
season = "Spring";
} else if (season.equals("Spring")) {
season = "Summer";
} else if (season.equals("Summer")) {
season = "Fall";
} else {
season = "Winter";
}
}
System.out.println("Season: " + season);
System.out.println();
}
}
}
