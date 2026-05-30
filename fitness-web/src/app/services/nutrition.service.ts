import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FoodItem, Meal, MealRequest, NutritionSummaryResponse } from '../models/nutrition.model';
import { ApiResponse } from '../models/report.model';
import { apiEndpoints } from '../core/config/api.config';

@Injectable({
  providedIn: 'root'
})
export class NutritionService {
  constructor(private http: HttpClient) {}

  searchFoodItems(query: string): Observable<ApiResponse<FoodItem[]>> {
    let params = new HttpParams().set('name', query);
    return this.http.get<ApiResponse<FoodItem[]>>(apiEndpoints.nutrition.foodItems, { params });
  }

  getFoodItems(): Observable<ApiResponse<FoodItem[]>> {
    return this.http.get<ApiResponse<FoodItem[]>>(apiEndpoints.nutrition.foodItems);
  }

  createMeal(request: MealRequest): Observable<ApiResponse<Meal>> {
    return this.http.post<ApiResponse<Meal>>(apiEndpoints.nutrition.meals, request);
  }

  getMeals(): Observable<ApiResponse<Meal[]>> {
    return this.http.get<ApiResponse<Meal[]>>(apiEndpoints.nutrition.meals);
  }

  getMealsByDate(date: string): Observable<ApiResponse<Meal[]>> {
    let params = new HttpParams().set('date', date);
    return this.http.get<ApiResponse<Meal[]>>(apiEndpoints.nutrition.meals, { params });
  }

  getMealHistory(from?: string, to?: string): Observable<ApiResponse<Meal[]>> {
    let params = new HttpParams();

    if (from) {
      params = params.set('from', from);
    }

    if (to) {
      params = params.set('to', to);
    }

    return this.http.get<ApiResponse<Meal[]>>(apiEndpoints.nutrition.mealHistory, { params });
  }

  getNutritionSummary(date?: string): Observable<ApiResponse<NutritionSummaryResponse>> {
    const params = date ? new HttpParams().set('date', date) : undefined;
    return this.http.get<ApiResponse<NutritionSummaryResponse>>(apiEndpoints.nutrition.summary, { params });
  }

  deleteMeal(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${apiEndpoints.nutrition.meals}/${id}`);
  }
}
