package com.example.mascart.adapters;

import android.content.Context;
import android.content.Intent;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StrikethroughSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mascart.fragments.ProductDetailFragment;
import com.example.mascart.models.Product;
import com.example.mascart.R;
import java.util.ArrayList;

public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.ViewHolder>{
    private Context context;
    private ArrayList<Product> wishlistArrayList;
    public WishlistAdapter(Context context, ArrayList<Product> products) {
        this.context = context;
        this.wishlistArrayList = products;
    }

    @NonNull
    @Override
    public WishlistAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.item_wishlist, parent,false);
        return new WishlistAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WishlistAdapter.ViewHolder holder, int position) {
        Product currentProduct = wishlistArrayList.get(position);
        holder.Product_name.setText(currentProduct.getProduct_name());
        holder.Product_desc.setText(currentProduct.getProduct_desc());
        holder.Product_Image.setImageResource(currentProduct.getProduct_image());

        String originalPriceText = "₹" + currentProduct.getOriginalPrice();
        SpannableString spannable = new SpannableString(originalPriceText);
        spannable.setSpan(
                new StrikethroughSpan(),
                0,
                originalPriceText.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );

        holder.Product_Original_Price.setText(spannable);
        holder.Product_Discount_Price.setText("₹" + currentProduct.getDiscountPrice());
        holder.itemView.setOnClickListener(v -> {
            ProductDetailFragment detailFragment=ProductDetailFragment.newInstance(currentProduct.getProduct_id());
            if (context instanceof androidx.fragment.app.FragmentActivity) {
                ((androidx.fragment.app.FragmentActivity) context)
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, detailFragment)
                        .addToBackStack(null)
                        .commit();
            }

        });
    }

    @Override
    public int getItemCount() {
        return wishlistArrayList != null ? wishlistArrayList.size() : 0;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView Product_name;
        TextView Product_desc;
        ImageView Product_Image;
        TextView Product_Original_Price;
        TextView Product_Discount_Price;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            Product_name=itemView.findViewById(R.id.item_Wish_Product_name);
            Product_desc=itemView.findViewById(R.id.item_Wish_Product_Desc);
            Product_Image=itemView.findViewById(R.id.item_Wish_Product_Image);
            Product_Original_Price=itemView.findViewById(R.id.item_Wish_Product_Original_Price);
            Product_Discount_Price=itemView.findViewById(R.id.item_Wish_Product_Discount_Price);
        }
    }
}
