package mealplanner;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class Recipe {

    private String name;
    private Category category;
    private LinkedHashSet<String> ingredients;

    public Recipe(String name, Category category, LinkedHashSet<String> ingredients) throws IllegalArgumentException{
        this.name = name;
        this.category = category;
        this.ingredients = ingredients;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public Set<String> getIngredients() {
        return Collections.unmodifiableSet(ingredients);
    }

    public void addIngredient(String ingredient) {
        ingredients.add(ingredient);
    }

    @Override
    public String toString() {
        return "\nName: " + this.name + "\nIngredients:\n" + this.formattedIngredients() + "\n";
    }

    public String formattedIngredients() {
        return ingredients.stream().collect(Collectors.joining("\n"));
    }

}
