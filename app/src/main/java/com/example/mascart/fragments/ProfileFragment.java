package com.example.mascart.fragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.mascart.R;
import com.example.mascart.activities.LoginActivity;
import com.example.mascart.database.DBHelper;
import com.example.mascart.databinding.FragmentProfileBinding;
import com.example.mascart.utils.SessionManager;
import com.example.mascart.utils.Ui;
import com.example.mascart.utils.Validation;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    SessionManager sessionManager;
    DBHelper dbHelper;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager=SessionManager.getInstance(requireContext());
        dbHelper=DBHelper.getInstance(requireContext());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding=FragmentProfileBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.etNameProfile.setText(sessionManager.getName());
        binding.etEmailProfile.setText(sessionManager.getEmail());
        binding.etContactProfile.setText(sessionManager.getContact());
        setdata(false);
        binding.btnEditProfile.setOnClickListener(v->{
            setdata(true);
            binding.btnEditProfile.setVisibility(View.GONE);
            binding.btnUpdateProfile.setVisibility(View.VISIBLE);

        });
        binding.btnUpdateProfile.setOnClickListener(v->{
            if (!validateForm()) {
                return;
            }
            updateProfile();
        });
        binding.btnLogOut.setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
        });

    }

    private void updateProfile() {

        String name = Validation.value(binding.etNameProfile);
        String email = Validation.value(binding.etEmailProfile);
        String contact = Validation.value(binding.etContactProfile);

        int userId = sessionManager.getUserId();
        boolean hasError = false;

        if (dbHelper.isEmailExistsForOtherUser(email, userId)) {
            binding.etEmailProfile.setError("Email already in use");
            binding.etEmailProfile.requestFocus();
            hasError = true;
        }

        if (dbHelper.isContactExistForOtherUser(contact, userId)) {
            binding.etContactProfile.setError("Contact number already in use");
            if (!hasError) {
                binding.etContactProfile.requestFocus();
            }
            hasError = true;
        }

        if (hasError) {
            return;
        }

        boolean updated = dbHelper.updateUserProfile(userId, name, email, contact);
        if (updated) {
            sessionManager.upadateSession(name, email, contact);
            setdata(false);
            binding.btnUpdateProfile.setVisibility(View.GONE);
            binding.btnEditProfile.setVisibility(View.VISIBLE);
            Ui.toast(requireContext(), "Profile updated successfully");
        } else {
            Ui.toast(requireContext(), "Failed to update profile. Email or contact already exists.");
        }
    }

    private boolean validateForm() {

        return Validation.name(binding.etNameProfile)
                && Validation.email(binding.etEmailProfile)
                && Validation.mobile(binding.etContactProfile);
    }
    private void setdata(Boolean b){
        binding.etNameProfile.setEnabled(b);
        binding.etEmailProfile.setEnabled(b);
        binding.etContactProfile.setEnabled(b);
    }
}