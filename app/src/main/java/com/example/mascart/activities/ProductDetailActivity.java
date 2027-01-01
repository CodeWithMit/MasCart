package com.example.mascart.activities;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mascart.R;
import com.example.mascart.database.DBHelper;
import com.example.mascart.databinding.ActivityProductBinding;
import com.example.mascart.databinding.ActivityProductDetailBinding;
import com.example.mascart.models.Product;
import com.example.mascart.utils.SessionManager;
import com.example.mascart.utils.Ui;

public class ProductDetailActivity extends AppCompatActivity {
    private boolean isWishlist = false;
    private ActivityProductDetailBinding binding;
    DBHelper dbHelper;
    private int productId = -1;
    private int userId = -1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding=ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent=getIntent();
        productId=intent.getIntExtra("product_id",0);
        dbHelper=DBHelper.getInstance(this);
        userId= SessionManager.getInstance(this).getUserId();
        if (productId != -1) {
            loadProductDetails();
            setupWishlistButton();
        }

    }
    private void loadProductDetails() {
        Product product = dbHelper.getProductById(productId);
        if (product == null) {
            Ui.toast(this, "Product not found");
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
    private void setupWishlistButton() {
        isWishlist = (userId != -1) && dbHelper.isInWishlist(userId, productId);
        updateWishlistIcon();

        binding.productwishlist.setOnClickListener(v -> {
            if (userId == -1) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                return;
            }

            isWishlist = dbHelper.toggleWishlist(userId, productId);
            updateWishlistIcon();
            String message = isWishlist ? "Added To Wishlist!" : "Removed From Wishlist";
            Ui.toast(this, message);
        });
    }
    private void updateWishlistIcon() {
        binding.productwishlist.setImageResource(
                isWishlist ? R.drawable.wishlist_fill : R.drawable.wishlist_empty
        );
    }


}