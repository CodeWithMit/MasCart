package com.example.mascart.activities;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mascart.R;
import com.example.mascart.adapters.ProductAdapter;
import com.example.mascart.database.DBHelper;
import com.example.mascart.models.Product;
import com.example.mascart.utils.ConstantName;

import java.util.ArrayList;

public class ProductActivity extends AppCompatActivity {

    ArrayList<Product> products;
    RecyclerView recyclerView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_product);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent intent=getIntent();
        int SUB_CATEGORY_ID=intent.getIntExtra("SUB_CATEGORY_ID",0);
        DBHelper dbHelper=DBHelper.getInstance(this);
        recyclerView=findViewById(R.id.Product_RecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        ProductAdapter adapter=new ProductAdapter(this,dbHelper.getAllProductsBySubCategoryID(SUB_CATEGORY_ID));
        recyclerView.setAdapter(adapter);

    }
}