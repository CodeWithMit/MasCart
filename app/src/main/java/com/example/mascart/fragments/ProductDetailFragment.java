package com.example.mascart.fragments;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Paint;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.mascart.database.DBHelper;
import com.example.mascart.models.Product;
import com.example.mascart.utils.ConstantName;
import com.example.mascart.R;
import com.example.mascart.databinding.FragmentProductDetailBinding;
import com.example.mascart.utils.SessionManager;
import com.example.mascart.utils.Ui;

public class ProductDetailFragment extends Fragment {

    public static final String RESULT_WISHLIST_UPDATED = "result_wishlist_updated";
    private static final String ARG_PRODUCT_ID = "product_id";

    private FragmentProductDetailBinding binding;
    private DBHelper dbHelper;
    private int productId = -1;
    private int userId = -1;
    private boolean isWishlist = false;
    public static ProductDetailFragment newInstance(int productId) {
        ProductDetailFragment fragment = new ProductDetailFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_PRODUCT_ID,productId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments()!=null){
            productId=getArguments().getInt(ARG_PRODUCT_ID,-1);
        }
        SessionManager sessionManager=SessionManager.getInstance(requireContext());
        userId=sessionManager.getUserId();
        dbHelper=DBHelper.getInstance(requireContext());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
       binding= FragmentProductDetailBinding.inflate(inflater,container,false);
       return binding.getRoot();
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (productId != -1) {
            loadProductDetails();
            setupWishlistButton();
        }

    }

    private void setupWishlistButton() {
        isWishlist = (userId != -1) && dbHelper.isInWishlist(userId, productId);
        updateWishlistIcon();

        binding.productwishlist.setOnClickListener(v -> {
            if (userId == -1) {
                Toast.makeText(requireContext(), "Please login first", Toast.LENGTH_SHORT).show();
                return;
            }

            isWishlist = dbHelper.toggleWishlist(userId, productId);
            updateWishlistIcon();
            getParentFragmentManager().setFragmentResult(RESULT_WISHLIST_UPDATED, new Bundle());

            String message = isWishlist ? "Added To Wishlist!" : "Removed From Wishlist";
            Ui.toast(requireContext(), message);
        });
    }
    private void updateWishlistIcon() {
        binding.productwishlist.setImageResource(
                isWishlist ? R.drawable.wishlist_fill : R.drawable.wishlist_empty
        );
    }

    private void loadProductDetails() {
        Product product = dbHelper.getProductById(productId);
        if (product == null) {
            Ui.toast(requireContext(), "Product not found");
            return;
        }
        binding.productDetailName.setText(product.getProduct_name());
        binding.productDetailDesc.setText(product.getProduct_desc());
        binding.productDetailDiscountPrice.setText("₹" + product.getDiscountPrice());

        binding.productDetailOriginalPrice.setText("₹" + product.getOriginalPrice());
        binding.productDetailOriginalPrice.setPaintFlags(
                binding.productDetailOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
        );

        if (product.getProduct_image() != 0) {
            binding.productDetailImage.setImageResource(product.getProduct_image());
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;

    }
}