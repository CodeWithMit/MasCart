package com.example.mascart.fragments;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.mascart.R;
import com.example.mascart.adapters.CategoryAdapter;
import com.example.mascart.adapters.SubCategoryAdapter;
import com.example.mascart.database.DBHelper;
import com.example.mascart.databinding.FragmentCategoryBinding;
import com.example.mascart.models.CategoryModel;
import com.example.mascart.models.SubCategory;

import java.util.ArrayList;


public class CategoryFragment extends Fragment {
    private FragmentCategoryBinding binding;
    private DBHelper dbHelper;
    protected final ArrayList<CategoryModel> categoryModels=new ArrayList<>();
    protected ArrayList<CategoryModel>defaultCategory(){
        ArrayList<CategoryModel> c=new ArrayList<>();
        c.add(new CategoryModel("Electronics",R.drawable.electronics));
        c.add(new CategoryModel("Cloths",R.drawable.clothes));
        c.add(new CategoryModel("Books",R.drawable.books));
        return  c;
    }
    protected ArrayList<SubCategory>defaultSubCategory(){
        ArrayList<SubCategory> subC=new ArrayList<>();
        subC.add(new SubCategory("Earbuds",R.drawable.earbuds,1));
        subC.add(new SubCategory("Headphones",R.drawable.headphone,1));
        subC.add(new SubCategory("Mobile Phone",R.drawable.mobile,1));
        subC.add(new SubCategory("Shirts",R.drawable.shirt,2));
        subC.add(new SubCategory("Jeans",R.drawable.jeans,2));
        subC.add(new SubCategory("T-shirts",R.drawable.thsirt,2));
        subC.add(new SubCategory("Fiction",R.drawable.fiction,3));
        subC.add(new SubCategory("Horror",R.drawable.horror,3));
        subC.add(new SubCategory("Novel",R.drawable.novel,3));
        return subC;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper=DBHelper.getInstance(requireContext());
        dbHelper.seedDefaultCategory(defaultCategory());
        dbHelper.seedDefaultSubCategory(defaultSubCategory());
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding=FragmentCategoryBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    private SubCategoryAdapter subCategoryAdapter;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        categoryModels.clear();
        categoryModels.addAll(dbHelper.getAllCategory());

        binding.CategoryRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        CategoryAdapter adapter = new CategoryAdapter(requireContext(), categoryModels, this::loadSubCategoriesForCategory);
        binding.CategoryRecyclerView.setAdapter(adapter);

        binding.subcategoryRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        subCategoryAdapter = new SubCategoryAdapter(requireContext(), new ArrayList<>());
        binding.subcategoryRecyclerView.setAdapter(subCategoryAdapter);

        if (!categoryModels.isEmpty()) {
            loadSubCategoriesForCategory(categoryModels.get(0));
        }
    }

    private void loadSubCategoriesForCategory(CategoryModel category) {
        if (category == null) return;
        binding.tvsubcategory.setText(category.getName());
        ArrayList<SubCategory> list = dbHelper.getAllSubCategoryByCategoryID(category.getId());
        subCategoryAdapter.setSubCategories(list);
    }

}