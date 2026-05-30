package com.fitness.fitness_app.service;

import com.fitness.fitness_app.dto.request.MealRequest;
import com.fitness.fitness_app.dto.response.NutritionSummaryResponse;
import com.fitness.fitness_app.entity.FoodItem;
import com.fitness.fitness_app.entity.Meal;
import com.fitness.fitness_app.entity.MealItem;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.repository.FoodItemRepository;
import com.fitness.fitness_app.repository.MealItemRepository;
import com.fitness.fitness_app.repository.MealRepository;
import com.fitness.fitness_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NutritionService {

    private final MealRepository mealRepository;
    private final MealItemRepository mealItemRepository;
    private final FoodItemRepository foodItemRepository;
    private final UserRepository userRepository;

    @Transactional
    public Meal createMeal(Long userId, MealRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Meal meal = Meal.builder()
                .user(user)
                .mealType(request.getMealType())
                .mealDate(request.getMealDate() != null ? request.getMealDate() : LocalDate.now())
                .name(request.getName())
                .notes(request.getNotes())
                .totalCalories(request.getTotalCalories() != null ? request.getTotalCalories() : 0.0)
                .totalProteins(request.getTotalProteins() != null ? request.getTotalProteins() : 0.0)
                .totalCarbs(request.getTotalCarbs() != null ? request.getTotalCarbs() : 0.0)
                .totalFats(request.getTotalFats() != null ? request.getTotalFats() : 0.0)
                .build();

        meal = mealRepository.save(meal);

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            double totalCal = 0, totalProt = 0, totalCarb = 0, totalFat = 0;

            for (MealRequest.MealItemRequest itemReq : request.getItems()) {
                FoodItem food = foodItemRepository.findById(itemReq.getFoodItemId())
                        .orElseThrow(() -> new RuntimeException("Food item not found"));

                MealItem item = MealItem.builder()
                        .meal(meal)
                        .foodItem(food)
                        .quantityGrams(itemReq.getQuantityGrams())
                        .build();

                mealItemRepository.save(item);

                double factor = itemReq.getQuantityGrams() / 100.0;
                if (food.getCaloriesPer100g() != null)  totalCal  += food.getCaloriesPer100g()  * factor;
                if (food.getProteinsPer100g() != null)  totalProt += food.getProteinsPer100g()  * factor;
                if (food.getCarbsPer100g() != null)     totalCarb += food.getCarbsPer100g()     * factor;
                if (food.getFatsPer100g() != null)      totalFat  += food.getFatsPer100g()      * factor;
            }

            meal.setTotalCalories(totalCal);
            meal.setTotalProteins(totalProt);
            meal.setTotalCarbs(totalCarb);
            meal.setTotalFats(totalFat);
            meal = mealRepository.save(meal);
        }

        return meal;
    }

    public List<Meal> getMealsByDate(Long userId, LocalDate date) {
        return mealRepository.findByUserIdAndMealDateOrderByMealTypeAsc(userId, date);
    }

    public List<Meal> getMealsByPeriod(Long userId, LocalDate from, LocalDate to) {
        return mealRepository.findByUserIdAndMealDateBetweenOrderByMealDateDesc(userId, from, to);
    }

    public NutritionSummaryResponse getDailySummary(Long userId, LocalDate date) {
        return NutritionSummaryResponse.builder()
                .date(date)
                .totalCalories(orZero(mealRepository.sumCaloriesByUserAndDate(userId, date)))
                .totalProteins(orZero(mealRepository.sumProteinsByUserAndDate(userId, date)))
                .totalCarbs(orZero(mealRepository.sumCarbsByUserAndDate(userId, date)))
                .totalFats(orZero(mealRepository.sumFatsByUserAndDate(userId, date)))
                .build();
    }

    @Transactional
    public void deleteMeal(Long userId, Long mealId) {
        Meal meal = mealRepository.findById(mealId)
                .orElseThrow(() -> new RuntimeException("Meal not found"));
        if (!meal.getUser().getId().equals(userId)) throw new RuntimeException("Access denied");
        mealItemRepository.deleteByMealId(mealId);
        mealRepository.delete(meal);
    }

    public List<FoodItem> searchFoodItems(String name) {
        return foodItemRepository.findByNameContainingIgnoreCase(name);
    }

    public List<FoodItem> getAllFoodItems() {
        return foodItemRepository.findAll();
    }

    public FoodItem createFoodItem(FoodItem foodItem) {
        return foodItemRepository.save(foodItem);
    }

    private Double orZero(Double val) {
        return val != null ? val : 0.0;
    }
}
