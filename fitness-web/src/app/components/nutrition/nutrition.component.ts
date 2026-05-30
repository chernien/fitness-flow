import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import Swal from 'sweetalert2';
import { NutritionService } from '../../services/nutrition.service';
import { Meal, FoodItem, MealRequest, NutritionSummaryResponse } from '../../models/nutrition.model';

@Component({
  selector: 'app-nutrition',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './nutrition.component.html',
  styleUrl: './nutrition.component.css'
})
export class NutritionComponent implements OnInit {
  meals: Meal[] = [];
  foodItems: FoodItem[] = [];
  summary: NutritionSummaryResponse | null = null;
  loading = true;
  error = '';
  showForm = false;
  activeTab: 'today' | 'history' | 'summary' | 'foods' = 'today';

  // Meal form
  mealDate = new Date().toISOString().split('T')[0];
  mealType = 'BREAKFAST';
  mealName = '';
  totalCalories = 0;
  totalProteins = 0;
  totalCarbs = 0;
  totalFats = 0;
  notes = '';
  selectedFoodId = 0;
  quantityGrams = 100;

  // History filter
  historyFrom = '';
  historyTo = '';
  historyMeals: Meal[] = [];
  historyLoading = false;

  // Food search
  foodSearchQuery = '';
  foodSearchResults: FoodItem[] = [];

  // Date filter
  filterDate = new Date().toISOString().split('T')[0];
  summaryDate = new Date().toISOString().split('T')[0];

  readonly mealTypes = ['BREAKFAST', 'LUNCH', 'DINNER', 'SNACK'];

  constructor(
    private nutritionService: NutritionService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.loadMeals();
    this.loadFoodItems();
    this.loadSummary();
  }

  loadMeals() {
    this.loading = true;
    this.nutritionService.getMealsByDate(this.filterDate).subscribe({
      next: (response) => {
        this.meals = response.data || [];
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error = err.error?.message || 'Failed to load meals';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  loadFoodItems() {
    this.nutritionService.getFoodItems().subscribe({
      next: (response) => {
        this.foodItems = response.data || [];
        this.cdr.markForCheck();
      },
      error: () => {}
    });
  }

  loadSummary() {
    this.nutritionService.getNutritionSummary(this.summaryDate).subscribe({
      next: (response) => {
        this.summary = response.data;
        this.cdr.markForCheck();
      },
      error: () => {}
    });
  }

  onFilterDateChange() {
    this.loadMeals();
  }

  onSummaryDateChange() {
    this.loadSummary();
  }

  searchFoods() {
    if (!this.foodSearchQuery.trim()) {
      this.foodSearchResults = [...this.foodItems];
      return;
    }
    this.nutritionService.searchFoodItems(this.foodSearchQuery.trim()).subscribe({
      next: (response) => {
        this.foodSearchResults = response.data || [];
        this.cdr.markForCheck();
      },
      error: (err) => { this.error = err.error?.message || 'Search failed'; }
    });
  }

  loadHistory() {
    if (!this.historyFrom || !this.historyTo) {
      this.error = 'Please select both from and to dates';
      return;
    }
    this.historyLoading = true;
    this.nutritionService.getMealHistory(this.historyFrom, this.historyTo).subscribe({
      next: (response) => {
        this.historyMeals = response.data || [];
        this.historyLoading = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error = err.error?.message || 'Failed to load history';
        this.historyLoading = false;
        this.cdr.markForCheck();
      }
    });
  }

  addMeal() {
    if (!this.mealType || !this.mealDate) {
      this.error = 'Please fill required fields';
      return;
    }
    if (!this.selectedFoodId) {
      this.error = 'Please choose a food item';
      return;
    }
    const request: MealRequest = {
      mealType: this.mealType,
      mealDate: this.mealDate,
      name: this.mealName || `${this.mealType} meal`,
      totalCalories: this.totalCalories,
      totalProteins: this.totalProteins,
      totalCarbs: this.totalCarbs,
      totalFats: this.totalFats,
      notes: this.notes,
      items: [{ foodItemId: this.selectedFoodId, quantityGrams: this.quantityGrams }]
    };
    this.nutritionService.createMeal(request).subscribe({
      next: (response) => {
        this.showForm = false;
        this.resetMealForm();
        void Swal.fire({ icon: 'success', title: 'Meal Logged!', text: response.message || 'Meal created successfully!', confirmButtonText: 'OK' })
          .then(() => { this.loadMeals(); this.loadSummary(); });
      },
      error: (err) => { this.error = err.error?.message || 'Failed to create meal'; }
    });
  }

  deleteMeal(id: number) {
    void Swal.fire({
      title: 'Delete meal?', icon: 'warning',
      showCancelButton: true, confirmButtonText: 'Yes, delete', cancelButtonText: 'Cancel'
    }).then(result => {
      if (result.isConfirmed) {
        this.nutritionService.deleteMeal(id).subscribe({
          next: (response) => {
            void Swal.fire({ icon: 'success', title: 'Deleted!', text: response.message || 'Meal deleted!', confirmButtonText: 'OK' })
              .then(() => { this.loadMeals(); this.loadSummary(); });
          },
          error: (err) => { this.error = err.error?.message || 'Failed to delete'; }
        });
      }
    });
  }

  private resetMealForm() {
    this.mealDate = new Date().toISOString().split('T')[0];
    this.mealType = 'BREAKFAST';
    this.mealName = '';
    this.totalCalories = 0;
    this.totalProteins = 0;
    this.totalCarbs = 0;
    this.totalFats = 0;
    this.notes = '';
    this.selectedFoodId = 0;
    this.quantityGrams = 100;
  }
}
