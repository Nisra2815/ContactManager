package com.example.contactmanager.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.contactmanager.R;
import com.example.contactmanager.databinding.ActivityContactDetailsBinding;
import com.example.contactmanager.models.Contact;
import com.example.contactmanager.viewmodel.ContactViewModel;

import java.io.File;

public class ContactDetailsActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CALL = 100;
    private static final int PERMISSION_REQUEST_SMS = 101;

    public static final String EXTRA_CONTACT_ID = "contact_id";

    private ActivityContactDetailsBinding binding;
    private ContactViewModel viewModel;
    private Contact currentContact;
    private String pendingPhoneNumber;
    private boolean pendingCallAction = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityContactDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        viewModel = new ViewModelProvider(this).get(ContactViewModel.class);

        int contactId = getIntent().getIntExtra(EXTRA_CONTACT_ID, -1);
        if (contactId != -1) {
            loadContact(contactId);
        } else {
            finish();
        }

        setupClickListeners();
    }

    private void loadContact(int contactId) {
        viewModel.getContactById(contactId).observe(this, contact -> {
            if (contact != null) {
                currentContact = contact;
                displayContact(contact);
            }
        });
    }

    private void displayContact(Contact contact) {
        setTitle(contact.getFullName());
        binding.tvContactName.setText(contact.getFullName());
        binding.tvContactPhone.setText(contact.getPhoneNumber());

        if (contact.getEmail() != null && !contact.getEmail().isEmpty()) {
            binding.tvContactEmail.setText(contact.getEmail());
        } else {
            binding.tvContactEmail.setText("No email");
        }

        if (contact.getImagePath() != null && !contact.getImagePath().isEmpty()) {
            File imageFile = new File(contact.getImagePath());
            if (imageFile.exists()) {
                Glide.with(this)
                        .load(imageFile)
                        .circleCrop()
                        .placeholder(R.drawable.ic_person)
                        .error(R.drawable.ic_person)
                        .into(binding.ivContactImage);
            } else {
                binding.ivContactImage.setImageResource(R.drawable.ic_person);
            }
        } else {
            binding.ivContactImage.setImageResource(R.drawable.ic_person);
        }

        updateFavoriteButton(contact.isFavorite());
    }

    private void setupClickListeners() {
        binding.btnCall.setOnClickListener(v -> {
            if (currentContact != null) {
                pendingPhoneNumber = currentContact.getPhoneNumber();
                pendingCallAction = true;
                checkCallPermissionAndMakeCall();
            }
        });

        binding.btnMessage.setOnClickListener(v -> {
            if (currentContact != null) {
                pendingPhoneNumber = currentContact.getPhoneNumber();
                pendingCallAction = false;
                checkSmsPermissionAndSendMessage();
            }
        });

        binding.btnVideoCall.setOnClickListener(v ->
                Toast.makeText(this, "Video call feature coming soon", Toast.LENGTH_SHORT).show());

        binding.btnFavorite.setOnClickListener(v -> toggleFavorite());
        binding.btnBlock.setOnClickListener(v -> toggleBlock());
        binding.btnShare.setOnClickListener(v -> shareContact());
    }

    private void checkCallPermissionAndMakeCall() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
            makeCall();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    PERMISSION_REQUEST_CALL);
        }
    }

    private void checkSmsPermissionAndSendMessage() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED) {
            sendMessage();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    PERMISSION_REQUEST_SMS);
        }
    }

    private void makeCall() {
        if (pendingPhoneNumber != null && !pendingPhoneNumber.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + pendingPhoneNumber));
            try {
                startActivity(intent);
            } catch (SecurityException e) {
                Toast.makeText(this, "Call permission denied", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Unable to make call", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void sendMessage() {
        if (pendingPhoneNumber != null && !pendingPhoneNumber.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("sms:" + pendingPhoneNumber));
            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Unable to open messaging app", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void toggleFavorite() {
        if (currentContact != null) {
            boolean newStatus = !currentContact.isFavorite();
            viewModel.updateFavoriteStatus(currentContact.getId(), newStatus);
            currentContact.setFavorite(newStatus);
            updateFavoriteButton(newStatus);
            Toast.makeText(this,
                    newStatus ? "Added to favorites" : "Removed from favorites",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void updateFavoriteButton(boolean isFavorite) {
        if (isFavorite) {
            binding.btnFavorite.setIconResource(R.drawable.ic_star_filled);
            binding.btnFavorite.setText("Favorite");
        } else {
            binding.btnFavorite.setIconResource(R.drawable.ic_star);
            binding.btnFavorite.setText("Add to Favorites");
        }
    }

    private void toggleBlock() {
        if (currentContact != null) {
            boolean newStatus = !currentContact.isBlocked();
            String message = newStatus ? "Block this contact?" : "Unblock this contact?";

            new AlertDialog.Builder(this)
                    .setTitle("Confirm")
                    .setMessage(message)
                    .setPositiveButton("Yes", (dialog, which) -> {
                        viewModel.updateBlockedStatus(currentContact.getId(), newStatus);
                        Toast.makeText(this,
                                newStatus ? "Contact blocked" : "Contact unblocked",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("No", null)
                    .show();
        }
    }

    private void shareContact() {
        if (currentContact != null) {
            String shareText = "Contact: " + currentContact.getFullName() +
                    "\nPhone: " + currentContact.getPhoneNumber();
            if (currentContact.getEmail() != null && !currentContact.getEmail().isEmpty()) {
                shareText += "\nEmail: " + currentContact.getEmail();
            }

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(shareIntent, "Share contact via"));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_contact_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_edit) {
            if (currentContact != null) {
                Intent intent = new Intent(this, AddEditContactActivity.class);
                intent.putExtra(AddEditContactActivity.EXTRA_CONTACT_ID, currentContact.getId());
                startActivity(intent);
            }
            return true;
        } else if (id == R.id.action_delete) {
            showDeleteConfirmation();
            return true;
        } else if (id == android.R.id.home) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Contact")
                .setMessage("Are you sure you want to delete this contact?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (currentContact != null) {
                        viewModel.delete(currentContact);
                        Toast.makeText(this, "Contact deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CALL) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                makeCall();
            } else {
                Toast.makeText(this, "Call permission denied", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == PERMISSION_REQUEST_SMS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendMessage();
            } else {
                Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}