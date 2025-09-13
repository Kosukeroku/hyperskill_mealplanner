package mealplanner;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class RecipeStorage {

    private static final String NO_MEALS_SAVED = "No meals saved. Add a meal first.";
    private Set<Recipe> recipes;
    private DatabaseManager databaseManager;
    private int maxMealId = 0;
    private int maxIngredientId = 0;

    public RecipeStorage(DatabaseManager databaseManager) {
        recipes = new LinkedHashSet<Recipe>();
        this.databaseManager = databaseManager;
        loadMaxIds();
        loadTables();
    }

    public void addRecipe(Recipe recipe) {
        recipes.add(recipe);
    }

    public Set<Recipe> getRecipes() {
        return Collections.unmodifiableSet(recipes);
    }

    private void loadMaxIds() {
        try (Connection conn = databaseManager.connect();
             Statement stmt = conn.createStatement()) {

            try (ResultSet rs = stmt.executeQuery("SELECT MAX(meal_id) FROM meals")) {
                if (rs.next()) {
                    maxMealId = rs.getInt(1);
                }
            }

            try (ResultSet rs = stmt.executeQuery("SELECT MAX(ingredient_id) FROM ingredients")) {
                if (rs.next()) {
                    maxIngredientId = rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load max IDs", e);
        }
    }

    public void loadTables() {
        String query = """
                SELECT m.meal_id, m.category, m.meal, i.ingredient
                FROM meals m
                INNER JOIN ingredients i ON m.meal_id = i.meal_id
                ORDER BY m.meal_id, i.ingredient_id
                """;

        try (Connection conn = databaseManager.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            Map<Integer, Recipe> recipeMap = new LinkedHashMap<>();

            while (rs.next()) {
                int mealId = rs.getInt("meal_id");
                String category = rs.getString("category");
                String meal = rs.getString("meal");
                String ingredient = rs.getString("ingredient");

                Recipe recipe = recipeMap.get(mealId);
                if (recipe == null) {
                    Category mealCategory = Category.valueOf(category.toUpperCase());
                    LinkedHashSet<String> ingredients = new LinkedHashSet<>();
                    ingredients.add(ingredient);

                    recipe = new Recipe(meal, mealCategory, ingredients);
                    recipeMap.put(mealId, recipe);
                } else {
                    recipe.addIngredient(ingredient);
                }
            }

            recipes.addAll(recipeMap.values());


        } catch (SQLException e) {
            throw new RuntimeException("Failed to load tables", e);
        }
    }

    public void addMealToDatabase(Recipe meal) {


        String addMeal = """
                INSERT INTO meals (category, meal)
                VALUES (?, ?)
                """;

        String addIngredients = """
                INSERT INTO ingredients (meal_id, ingredient)
                VALUES (?, ?)
                """;


        try (Connection conn = databaseManager.connect();
             PreparedStatement mealStmt = conn.prepareStatement(addMeal, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement ingredientStmt = conn.prepareStatement(addIngredients)) {

            mealStmt.setString(1, meal.getCategory().getName().toLowerCase());
            mealStmt.setString(2, meal.getName());
            mealStmt.executeUpdate();

            int mealId;
            try (ResultSet generatedKeys = mealStmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    mealId = generatedKeys.getInt(1);  // ← THIS IS THE GENERATED ID
                } else {
                    throw new SQLException("Failed to get generated meal ID");
                }
            }

            for (String ingredient : meal.getIngredients()) {
                ingredientStmt.setInt(1, mealId);
                ingredientStmt.setString(2, ingredient);
                ingredientStmt.addBatch();
            }
            ingredientStmt.executeBatch();


            recipes.add(meal);

        } catch (SQLException e) {
            System.out.println("Error adding meal\n" + meal);
            e.printStackTrace();
        }
    }

    public LinkedHashSet<Recipe> searchSpecificCategoryInDatabase(Category category) {
        String query = """
                SELECT m.meal_id, m.meal, i.ingredient
                FROM meals m
                INNER JOIN ingredients i ON m.meal_id = i.meal_id
                WHERE m.category = ?
                ORDER BY m.meal_id, i.ingredient_id;
                """;

        try (Connection conn = databaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, category.getName().toLowerCase());

            try (ResultSet rs = stmt.executeQuery()) {
                Map<Integer, Recipe> recipeMap = new LinkedHashMap<>();
                while (rs.next()) {
                    int mealId = rs.getInt("meal_id");
                    String meal = rs.getString("meal");
                    String ingredient = rs.getString("ingredient");

                    Recipe recipe = recipeMap.get(mealId);
                    if (recipe == null) {
                        LinkedHashSet<String> ingredients = new LinkedHashSet<>();
                        ingredients.add(ingredient);

                        recipe = new Recipe(meal, category, ingredients);
                        recipeMap.put(mealId, recipe);
                    } else {
                        recipe.addIngredient(ingredient);
                    }
                }
                return new LinkedHashSet<>(recipeMap.values());
            }

        } catch (SQLException e) {
            System.out.println("Error searching meals in database\n" + e);
            return new LinkedHashSet<>();
        }
    }


    @Override
    public String toString() {
        if (recipes.isEmpty()) {
            return NO_MEALS_SAVED;
        }
        return recipes.stream().map(Recipe::toString).collect(Collectors.joining("\n\n")) + "\n";
    }
}
