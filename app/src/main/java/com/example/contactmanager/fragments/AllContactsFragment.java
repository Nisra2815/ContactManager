package com.example.contactmanager.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.contactmanager.activities.ContactDetailsActivity;
import com.example.contactmanager.adapters.ContactAdapter;
import com.example.contactmanager.databinding.FragmentContactsBinding;
import com.example.contactmanager.models.Contact;
import com.example.contactmanager.viewmodel.ContactViewModel;

public class AllContactsFragment extends Fragment {

    private FragmentContactsBinding binding;
    private ContactViewModel viewModel;
    private ContactAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentContactsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(ContactViewModel.class);

        setupRecyclerView();
        observeContacts();
    }

    private void setupRecyclerView() {
        adapter = new ContactAdapter(requireContext());
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);

        adapter.setOnContactClickListener(new ContactAdapter.OnContactClickListener() {
            @Override
            public void onContactClick(Contact contact) {
                Intent intent = new Intent(requireContext(), ContactDetailsActivity.class);
                intent.putExtra(ContactDetailsActivity.EXTRA_CONTACT_ID, contact.getId());
                startActivity(intent);
            }

            @Override
            public void onContactLongClick(Contact contact) {
                // Handle long click if needed
            }
        });
    }

    private void observeContacts() {
        viewModel.getAllContacts().observe(getViewLifecycleOwner(), contacts -> {
            adapter.setContacts(contacts);
            updateEmptyState(contacts.isEmpty());
        });
    }

    public void filterContacts(String query) {
        if (query.isEmpty()) {
            observeContacts();
        } else {
            viewModel.searchContacts(query).observe(getViewLifecycleOwner(), contacts -> {
                adapter.setContacts(contacts);
                updateEmptyState(contacts.isEmpty());
            });
        }
    }

    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            binding.recyclerView.setVisibility(View.GONE);
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerView.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}