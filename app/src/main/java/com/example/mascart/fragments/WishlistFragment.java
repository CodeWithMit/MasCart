package com.example.mascart.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.mascart.R;
import com.example.mascart.adapters.ProductAdapter;
import com.example.mascart.adapters.WishlistAdapter;
import com.example.mascart.database.DBHelper;
import com.example.mascart.databinding.FragmentWishlistBinding;
import com.example.mascart.models.Product;
import com.example.mascart.utils.SessionManager;
import com.example.mascart.utils.Ui;

import java.util.ArrayList;

public class WishlistFragment extends Fragment {
    private FragmentWishlistBinding binding;
    private final ArrayList<Product> products = new ArrayList<>();
    private DBHelper dbHelper;
    private WishlistAdapter adapter;
    private int userId = -1;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper=DBHelper.getInstance(requireContext());
        SessionManager sessionManager=SessionManager.getInstance(requireContext());
        userId=sessionManager.getUserId();

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding=FragmentWishlistBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.wishlistRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new WishlistAdapter(requireContext(), products);
        binding.wishlistRecyclerView.setAdapter(adapter);
        refreshWishlist();

        getParentFragmentManager().setFragmentResultListener(
                ProductDetailFragment.RESULT_WISHLIST_UPDATED,
                getViewLifecycleOwner(),
                (requestKey, bundle) -> refreshWishlist()
        );
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshWishlist();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void refreshWishlist() {
        if (binding == null || adapter == null) {
            return;
        }
        products.clear();
        if (userId != -1) {
            products.addAll(dbHelper.getWishlistProducts(userId));
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}