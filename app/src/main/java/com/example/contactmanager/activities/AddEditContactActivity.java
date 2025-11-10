package com.example.contactmanager.activities;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.contactmanager.R;
import com.example.contactmanager.databinding.ActivityAddEditContactBinding;
import com.example.contactmanager.models.Contact;
import com.example.contactmanager.models.ContactGroup;
import com.example.contactmanager.utils.AndroidContactsUtils;
import com.example.contactmanager.utils.ImageUtils;
import com.example.contactmanager.viewmodel.ContactViewModel;
import com.example.contactmanager.viewmodel.GroupViewModel;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Activity to add or edit a contact.
 * Supports image capture, gallery selection, and duplicate phone checks.
 */
public class AddEditContactActivity extends AppCompatActivity {

    public static final String EXTRA_CONTACT_ID = "contact_id";

    private ActivityAddEditContactBinding binding;
    private ContactViewModel viewModel;
    private GroupViewModel groupViewModel;
    private Contact currentContact;
    private String selectedImagePath;
    private boolean isEditMode = false;
    private Uri cameraImageUri;
    private List<ContactGroup> allGroups = new ArrayList<>();
    private int selectedGroupId = 0;

    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private ActivityResultLauncher<String> storagePermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditContactBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Contact");
        }

        viewModel = new ViewModelProvider(this).get(ContactViewModel.class);
        groupViewModel = new ViewModelProvider(this).get(GroupViewModel.class);

        initializeLaunchers();
        loadGroups();

        int contactId = getIntent().getIntExtra(EXTRA_CONTACT_ID, -1);
        if (contactId != -1) {
            isEditMode = true;
            getSupportActionBar().setTitle("Edit Contact");
            loadContact(contactId);
        }

        binding.ivContactImage.setOnClickListener(v -> showImagePickerDialog());
        binding.btnChangeImage.setOnClickListener(v -> showImagePickerDialog());
        binding.btnSaveContact.setOnClickListener(v -> saveContact());
    }

    private void loadGroups() {
        groupViewModel.getAllGroups().observe(this, groups -> {
            if (groups != null) {
                allGroups = new ArrayList<>(groups);
                List<String> groupNames = new ArrayList<>();
                groupNames.add("No Group");
                for (ContactGroup group : groups) {
                    groupNames.add(group.getName());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        this, android.R.layout.simple_dropdown_item_1line, groupNames);
                binding.actvGroup.setAdapter(adapter);
                binding.actvGroup.setText("No Group", false);
            }
        });
    }

    private void initializeLaunchers() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && cameraImageUri != null) {
                        try {
                            selectedImagePath = ImageUtils.saveImageFromUri(this, cameraImageUri);
                            displayImage(selectedImagePath);
                            Toast.makeText(this, "Photo captured", Toast.LENGTH_SHORT).show();
                        } catch (IOException e) {
                            Toast.makeText(this, "Failed to save photo", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            try {
                                selectedImagePath = ImageUtils.saveImageFromUri(this, imageUri);
                                displayImage(selectedImagePath);
                                Toast.makeText(this, "Image selected", Toast.LENGTH_SHORT).show();
                            } catch (IOException e) {
                                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });

        cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) openCamera();
                    else Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();
                });

        storagePermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> openGallery());
    }

    private void loadContact(int contactId) {
        viewModel.getContactById(contactId).observe(this, contact -> {
            if (contact != null) {
                currentContact = contact;
                populateFields(contact);
            }
        });
    }

    private void populateFields(Contact contact) {
        binding.etFirstName.setText(contact.getFirstName());
        binding.etSurname.setText(contact.getSurname());
        binding.etPhone.setText(contact.getPhoneNumber());
        binding.etEmail.setText(contact.getEmail());

        if (contact.getImagePath() != null && !contact.getImagePath().isEmpty()) {
            selectedImagePath = contact.getImagePath();
            displayImage(selectedImagePath);
        }

        if (contact.getGroupId() > 0 && !allGroups.isEmpty()) {
            for (ContactGroup group : allGroups) {
                if (group.getId() == contact.getGroupId()) {
                    binding.actvGroup.setText(group.getName(), false);
                    selectedGroupId = group.getId();
                    break;
                }
            }
        }
    }

    private void showImagePickerDialog() {
        String[] options = {"Take Photo", "Choose from Gallery", "Remove Photo"};
        new AlertDialog.Builder(this)
                .setTitle("Select Photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) checkCameraPermissionAndOpen();
                    else if (which == 1) checkStoragePermissionAndOpenGallery();
                    else removePhoto();
                })
                .show();
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void checkStoragePermissionAndOpenGallery() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                storagePermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
            } else {
                openGallery();
            }
        } else {
            openGallery();
        }
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            try {
                File photoFile = ImageUtils.createImageFile(this);
                cameraImageUri = FileProvider.getUriForFile(this,
                        getPackageName() + ".fileprovider", photoFile);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
                intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                cameraLauncher.launch(intent);
            } catch (IOException e) {
                Toast.makeText(this, "Failed to create image file", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        galleryLauncher.launch(Intent.createChooser(intent, "Select Picture"));
    }

    private void removePhoto() {
        selectedImagePath = null;
        binding.ivContactImage.setImageResource(R.drawable.ic_person);
        Toast.makeText(this, "Photo removed", Toast.LENGTH_SHORT).show();
    }

    private void displayImage(String imagePath) {
        if (TextUtils.isEmpty(imagePath)) {
            binding.ivContactImage.setImageResource(R.drawable.ic_person);
            return;
        }
        File imageFile = new File(imagePath);
        if (imageFile.exists()) {
            Glide.with(this).load(imageFile).circleCrop()
                    .placeholder(R.drawable.ic_person).into(binding.ivContactImage);
        }
    }

    private void saveContact() {
        String firstName = binding.etFirstName.getText().toString().trim();
        String surname = binding.etSurname.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(firstName)) {
            binding.tilFirstName.setError("Required");
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            binding.tilPhone.setError("Required");
            return;
        }

        if (!isEditMode) {
            viewModel.checkDuplicateByPhone(phone, isDuplicate -> runOnUiThread(() -> {
                if (isDuplicate) {
                    new AlertDialog.Builder(this)
                            .setTitle("Duplicate Contact")
                            .setMessage("Phone number already exists!")
                            .setPositiveButton("OK", null)
                            .show();
                } else {
                    proceedToSave(firstName, surname, phone, email);
                }
            }));
        } else {
            proceedToSave(firstName, surname, phone, email);
        }
    }

    private void proceedToSave(String firstName, String surname, String phone, String email) {
        if (isEditMode && currentContact != null) {
            currentContact.setFirstName(firstName);
            currentContact.setSurname(surname);
            currentContact.setPhoneNumber(phone);
            currentContact.setEmail(email);
            currentContact.setImagePath(selectedImagePath);
            currentContact.setGroupId(selectedGroupId);

            viewModel.update(currentContact);
            AndroidContactsUtils.saveToAndroidContacts(this, currentContact);
            Toast.makeText(this, "Contact updated", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Contact newContact = new Contact(firstName, surname, phone, email, selectedImagePath);
            newContact.setGroupId(selectedGroupId);

            viewModel.insert(newContact, new com.example.contactmanager.repository.ContactRepository.OnContactInsertedListener() {
                @Override
                public void onContactInserted(long id) {
                    runOnUiThread(() -> {
                        AndroidContactsUtils.saveToAndroidContacts(AddEditContactActivity.this, newContact);
                        Toast.makeText(AddEditContactActivity.this, "Contact saved!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() ->
                            Toast.makeText(AddEditContactActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show());
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
