package mealplanner;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class UserInterface {
    private Scanner scanner;
    private RecipeStorage recipeStorage;
    private static final String MEAL_ADDED_MESSAGE = "The meal has been added!";
    private static final String INVALID_MEAL_MESSAGE = "Invalid meal!";
    private static final String WRONG_FORMAT_MESSAGE = "Wrong format. Use letters only!";
    private static final String MEAL_TYPE_QUESTION_MESSAGE = "Which meal do you want to add (%s, %s, %s)?\n";
    private static final String MEAL_NAME_QUESTION_MESSAGE = "Input the meal's name: ";
    private static final String INGREDIENT_QUESTION_MESSAGE = "Input the ingredients: ";
    private static final String ASK_ACTION_MESSAGE = "What would you like to do (add, show, exit)?";
    private static final String WRONG_CATEGORY_MESSAGE = "Wrong meal category! Choose from: breakfast, lunch, dinner.";
    private static final String CATEGORY_TO_PRINT_QUESTION = "Which category do you want to print (breakfast, lunch, dinner)?\n";
    private static final String BYE_MESSAGE = "Bye!";

    UserInterface(Scanner scanner, RecipeStorage recipeStorage) {
        this.scanner = scanner;
        this.recipeStorage = recipeStorage;
    }

    void start() {

        while (true) {
            try {
                askAction().run();
            } catch (Exception e) {
            }
        }
    }

    private Action askAction() {
        System.out.println(ASK_ACTION_MESSAGE);
        String input = scanner.nextLine();

        return switch (input) {
            case "add" -> () -> {
                try {
                    Category inputCategory = askCategoryForAdding();
                    String inputName = askName();
                    LinkedHashSet<String> ingredients = askIngredients();

                    Recipe toAdd = new Recipe(inputName, inputCategory, ingredients);
                    recipeStorage.addRecipe(toAdd);
                    recipeStorage.addMealToDatabase(toAdd);
                    System.out.println(MEAL_ADDED_MESSAGE);
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            };
            case "show" -> () -> {
                Category category = askCategoryForPrinting();
                LinkedHashSet<Recipe> results = recipeStorage.searchSpecificCategoryInDatabase(category);
                System.out.println("Category: " + category.getName());
                for (Recipe recipe : results) {
                    System.out.println(recipe);
                }
            };
            case "exit" -> () -> {
                System.out.println(BYE_MESSAGE);
                System.exit(0);
            };
            default -> throw new IllegalArgumentException();
        };
    }

    private Category askCategoryForAdding() throws IllegalArgumentException {
        System.out.printf(MEAL_TYPE_QUESTION_MESSAGE, Category.BREAKFAST.getName(), Category.LUNCH.getName(), Category.DINNER.getName());

        while (true) {
            try {
                return Category.valueOf(scanner.nextLine().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println(WRONG_CATEGORY_MESSAGE);
                System.out.printf(MEAL_TYPE_QUESTION_MESSAGE,
                        Category.BREAKFAST.getName().toLowerCase(),
                        Category.LUNCH.getName().toLowerCase(),
                        Category.DINNER.getName().toLowerCase());
            }
        }
    }

    private Category askCategoryForPrinting() throws IllegalArgumentException {
        System.out.printf(CATEGORY_TO_PRINT_QUESTION, Category.BREAKFAST.getName(), Category.LUNCH.getName(), Category.DINNER.getName());

        while (true) {
            try {
                return Category.valueOf(scanner.nextLine().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println(WRONG_CATEGORY_MESSAGE);
                System.out.printf(CATEGORY_TO_PRINT_QUESTION,
                        Category.BREAKFAST.getName().toLowerCase(),
                        Category.LUNCH.getName().toLowerCase(),
                        Category.DINNER.getName().toLowerCase());
            }
        }
    }

    private String askName() throws IllegalArgumentException {
        System.out.println(MEAL_NAME_QUESTION_MESSAGE);

        while (true) {
            String input = scanner.nextLine();

            if (validName(input)) {
                return input.trim();
            } else {
                System.out.println(WRONG_FORMAT_MESSAGE);
                System.out.println(MEAL_NAME_QUESTION_MESSAGE);
            }


        }
    }

    private LinkedHashSet<String> askIngredients() {
        System.out.println(INGREDIENT_QUESTION_MESSAGE);

        while (true) {

            String ingredients = scanner.nextLine();

            if (validIngredients(ingredients)) {
                return Arrays.stream(ingredients.split(","))
                        .map(String::trim)
                        .collect(Collectors.toCollection(LinkedHashSet::new));
            } else {
                System.out.println(WRONG_FORMAT_MESSAGE);
                System.out.println(INGREDIENT_QUESTION_MESSAGE);
            }

        }
    }

    private void printRecipes() {
        for (Recipe recipe : recipeStorage.getRecipes()) {
            System.out.println(recipe);
            System.out.println();
        }
    }

    private boolean validName(String input) {
        String regex = "[a-zA-Z][a-zA-Z ]*";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        return matcher.matches();
    }

    private boolean validIngredients(String input) {
        String regex = "[a-zA-Z]+([ ]+[a-zA-Z]+)*(,[ ]*[a-zA-Z]+([ ]+[a-zA-Z]+)*)*";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        return matcher.matches();
    }



}
