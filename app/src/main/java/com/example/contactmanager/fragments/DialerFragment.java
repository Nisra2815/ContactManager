package com.example.contactmanager.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.contactmanager.adapters.ContactAdapter;
import com.example.contactmanager.databinding.FragmentDialerBinding;
import com.example.contactmanager.models.Contact;
import com.example.contactmanager.utils.T9Utils;
import com.example.contactmanager.viewmodel.ContactViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * UPDATED FILE - Smart T9 Dialer with search
 */
public class DialerFragment extends Fragment {

    private FragmentDialerBinding binding;
    private ContactViewModel viewModel;
    private ContactAdapter adapter;
    private StringBuilder phoneNumber = new StringBuilder();
    private List<Contact> allContacts = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDialerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(ContactViewModel.class);

        setupRecyclerView();
        setupDialPad();
        loadContacts();

        binding.btnCall.setOnClickListener(v -> makeCall());
        binding.btnBackspace.setOnClickListener(v -> backspace());
        binding.btnBackspace.setOnLongClickListener(v -> {
            clearAll();
            return true;
        });
    }

    private void setupRecyclerView() {
        adapter = new ContactAdapter(requireContext());
        binding.rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSearchResults.setAdapter(adapter);

        adapter.setOnContactClickListener(new ContactAdapter.OnContactClickListener() {
            @Override
            public void onContactClick(Contact contact) {
                // Auto-fill phone number
                phoneNumber = new StringBuilder(contact.getPhoneNumber());
                binding.tvPhoneNumber.setText(phoneNumber.toString());
                // Make call
                makeCall();
            }

            @Override
            public void onContactLongClick(Contact contact) {
                // Just fill number without calling
                phoneNumber = new StringBuilder(contact.getPhoneNumber());
                binding.tvPhoneNumber.setText(phoneNumber.toString());
            }
        });
    }

    private void loadContacts() {
        viewModel.getAllContacts().observe(getViewLifecycleOwner(), contacts -> {
            if (contacts != null) {
                allContacts = contacts;
            }
        });
    }

    private void setupDialPad() {
        View.OnClickListener dialPadListener = v -> {
            String digit = (String) v.getTag();
            appendDigit(digit);
        };

        binding.btn0.setOnClickListener(dialPadListener);
        binding.btn1.setOnClickListener(dialPadListener);
        binding.btn2.setOnClickListener(dialPadListener);
        binding.btn3.setOnClickListener(dialPadListener);
        binding.btn4.setOnClickListener(dialPadListener);
        binding.btn5.setOnClickListener(dialPadListener);
        binding.btn6.setOnClickListener(dialPadListener);
        binding.btn7.setOnClickListener(dialPadListener);
        binding.btn8.setOnClickListener(dialPadListener);
        binding.btn9.setOnClickListener(dialPadListener);
        binding.btnStar.setOnClickListener(dialPadListener);
        binding.btnHash.setOnClickListener(dialPadListener);
    }

    private void appendDigit(String digit) {
        phoneNumber.append(digit);
        binding.tvPhoneNumber.setText(phoneNumber.toString());

        // Perform T9 search
        performT9Search(phoneNumber.toString());
    }

    private void performT9Search(String query) {
        if (TextUtils.isEmpty(query)) {
            // Show no results
            adapter.setContacts(new ArrayList<>());
            binding.rvSearchResults.setVisibility(View.GONE);
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setText("Enter number to search");
            return;
        }

        // Filter contacts using T9
        List<Contact> matches = T9Utils.filterByT9(allContacts, query);

        if (matches.isEmpty()) {
            binding.rvSearchResults.setVisibility(View.GONE);
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setText("No matches found");
        } else {
            binding.rvSearchResults.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setVisibility(View.GONE);
            adapter.setContacts(matches);
        }
    }

    private void backspace() {
        if (phoneNumber.length() > 0) {
            phoneNumber.deleteCharAt(phoneNumber.length() - 1);
            binding.tvPhoneNumber.setText(phoneNumber.toString());
            performT9Search(phoneNumber.toString());
        }
    }

    private void clearAll() {
        phoneNumber = new StringBuilder();
        binding.tvPhoneNumber.setText("");
        adapter.setContacts(new ArrayList<>());
        binding.rvSearchResults.setVisibility(View.GONE);
        binding.tvEmptyState.setVisibility(View.VISIBLE);
        binding.tvEmptyState.setText("Enter number to search");
    }

    private void makeCall() {
        String number = phoneNumber.toString();
        if (!number.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + number));
            try {
                startActivity(intent);
            } catch (SecurityException e) {
                Toast.makeText(requireContext(), "Call permission required", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(requireContext(), "Please enter a phone number", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}