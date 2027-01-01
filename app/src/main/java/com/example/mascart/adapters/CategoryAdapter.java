package com.example.mascart.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.example.mascart.R;
import com.example.mascart.models.CategoryModel;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.Adapter;

import java.util.ArrayList;

public class CategoryAdapter extends Adapter<CategoryAdapter.ViewHolder> {
    Context context;

    ArrayList<CategoryModel> categories;
public CategoryAdapter(Context context, ArrayList<CategoryModel> categories) {
    this.categories=categories;
    this.context=context;
}

    @NonNull
    @Override
    public CategoryAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.item_category, parent,false);
        return new ViewHolder(view);
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView textView;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            image=itemView.findViewById(R.id.item_category_Image);
            textView=itemView.findViewById(R.id.item_category_name);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryAdapter.ViewHolder holder, int position) {
        holder.image.setImageResource(categories.get(position).getImage());
        holder.textView.setText(categories.get(position).getName());

        holder.itemView.setOnClickListener(v -> {

        });

    }

    @Override
    public int getItemCount() {
        return categories.size();
    }


}