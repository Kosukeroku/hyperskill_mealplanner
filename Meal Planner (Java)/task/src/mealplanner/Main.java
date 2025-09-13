package mealplanner;

import java.util.Scanner;

public class Main {
  public static void main(String[] args) {

    Scanner scanner = new Scanner(System.in);
    DatabaseManager databaseManager = new DatabaseManager();
    RecipeStorage recipeStorage = new RecipeStorage(databaseManager);

    UserInterface userInterface = new UserInterface(scanner, recipeStorage);
    userInterface.start();

  }
}