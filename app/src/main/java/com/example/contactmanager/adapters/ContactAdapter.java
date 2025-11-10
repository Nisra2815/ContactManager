package com.example.contactmanager.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.contactmanager.R;
import com.example.contactmanager.models.Contact;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {

    private Context context;
    private List<Contact> contacts = new ArrayList<>();
    private OnContactClickListener listener;

    public ContactAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        Contact contact = contacts.get(position);

        holder.tvName.setText(contact.getFullName());
        holder.tvPhone.setText(contact.getPhoneNumber());

        // Show/hide favorite icon
        holder.ivFavorite.setVisibility(contact.isFavorite() ? View.VISIBLE : View.GONE);

        // Load contact image or show initials
        if (contact.getImagePath() != null && !contact.getImagePath().isEmpty()) {
            File imageFile = new File(contact.getImagePath());
            if (imageFile.exists()) {
                Glide.with(context)
                        .load(imageFile)
                        .circleCrop()
                        .placeholder(R.drawable.ic_person)
                        .into(holder.ivContactImage);
                holder.tvInitials.setVisibility(View.GONE);
                holder.ivContactImage.setVisibility(View.VISIBLE);
            } else {
                showInitials(holder, contact);
            }
        } else {
            showInitials(holder, contact);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onContactClick(contact);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onContactLongClick(contact);
            }
            return true;
        });
    }

    private void showInitials(ContactViewHolder holder, Contact contact) {
        holder.ivContactImage.setVisibility(View.GONE);
        holder.tvInitials.setVisibility(View.VISIBLE);
        holder.tvInitials.setText(contact.getInitials());
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    public void setContacts(List<Contact> contacts) {
        final List<Contact> oldList = this.contacts;
        this.contacts = contacts;

        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return oldList.size();
            }

            @Override
            public int getNewListSize() {
                return contacts.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return oldList.get(oldItemPosition).getId() == contacts.get(newItemPosition).getId();
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                Contact oldContact = oldList.get(oldItemPosition);
                Contact newContact = contacts.get(newItemPosition);
                return oldContact.getFullName().equals(newContact.getFullName()) &&
                        oldContact.getPhoneNumber().equals(newContact.getPhoneNumber()) &&
                        oldContact.isFavorite() == newContact.isFavorite();
            }
        });

        diffResult.dispatchUpdatesTo(this);
    }

    public Contact getContactAt(int position) {
        return contacts.get(position);
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPhone, tvInitials;
        ImageView ivContactImage, ivFavorite;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvContactName);
            tvPhone = itemView.findViewById(R.id.tvContactPhone);
            tvInitials = itemView.findViewById(R.id.tvContactInitials);
            ivContactImage = itemView.findViewById(R.id.ivContactImage);
            ivFavorite = itemView.findViewById(R.id.ivFavoriteIcon);
        }
    }

    public interface OnContactClickListener {
        void onContactClick(Contact contact);
        void onContactLongClick(Contact contact);
    }

    public void setOnContactClickListener(OnContactClickListener listener) {
        this.listener = listener;
    }
}