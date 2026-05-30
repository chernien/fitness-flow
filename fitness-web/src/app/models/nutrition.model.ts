export interface FoodItem {
  id: number;
  name: string;
  brand?: string;
  category?: string;
  caloriesPer100g?: number;
  proteinsPer100g?: number;
  carbsPer100g?: number;
  fatsPer100g?: number;
  fiberPer100g?: number;
}

export interface Meal {
  id: number;
  mealType: string;
  mealDate: string;
  name: string;
  totalCalories: number;
  totalProteins: number;
  totalCarbs: number;
  totalFats: number;
  notes?: string;
  createdAt: string;
}

export interface MealItem {
  id: number;
  mealId: number;
  foodItemId: number;
  quantityGrams: number;
}

export interface MealRequest {
  mealType: string;
  mealDate: string;
  name: string;
  totalCalories: number;
  totalProteins: number;
  totalCarbs: number;
  totalFats: number;
  notes?: string;
  items: MealItemInput[];
}

export interface MealItemInput {
  foodItemId: number;
  quantityGrams: number;
}

export interface NutritionSummaryResponse {
  date: string;
  totalCalories: number;
  totalProteins: number;
  totalCarbs: number;
  totalFats: number;
}
